<template>
  <el-config-provider :locale="zhCn">
    <div class="layout-category">
      <div class="header">
        <div class="page-head">
          <div class="page-title">
            <span class="page-code">NCT-127 / 04</span>
            <h2>分类管理</h2>
            <span class="page-en">Book Categories</span>
          </div>
          <div class="page-meta">
            <span>TOTAL</span>
            <b>{{ total }}</b>
            <span>CATEGORIES</span>
          </div>
        </div>

        <div class="action-bar">
          <div class="toolbar">
            <el-input
              v-model="keyword"
              type="text"
              style="width: 220px;"
              placeholder="请输入分类名称搜索"
              clearable
              @keyup.enter="handleSearch"
            ></el-input>
            <el-button type="primary" :loading="loading" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </div>
          <el-button type="success" class="btn-add" @click="openCreate">
            <span class="btn-mark">+</span>添加分类
          </el-button>
        </div>

        <div class="table-wrap">
          <el-table
            v-loading="loading"
            element-loading-text="数据加载中..."
            border
            :data="pagedCategories"
            height="100%"
          >
            <el-table-column label="排序" prop="sort" width="90" align="center"></el-table-column>
            <el-table-column label="分类名称" prop="name" min-width="220">
              <template #default="scope">
                <span class="cat-name cat-link" title="查看该分类下的图书" @click="goBooks(scope.row)">{{ scope.row.name }}</span>
              </template>
            </el-table-column>
            <el-table-column label="图书种数" width="120" align="center">
              <template #default="scope">
                <el-tag
                  class="sticker-tag cat-count"
                  :class="(scope.row.bookCount ?? 0) > 0 ? 'is-on' : 'is-off'"
                  title="查看该分类下的图书"
                  @click="goBooks(scope.row)"
                >
                  {{ scope.row.bookCount ?? 0 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" width="170">
              <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="190">
              <template #default="scope">
                <el-button type="warning" @click="openEdit(scope.row)">编辑</el-button>
                <el-button @click="handleDeleteRow(scope.row)">删除</el-button>
              </template>
            </el-table-column>
            <template #empty>
              <div v-if="!loading && loadError" class="load-error">
                <el-text type="danger">{{ loadError }}</el-text>
                <el-button type="primary" size="small" @click="fetchCategories">重新加载</el-button>
              </div>
              <el-empty v-else-if="!loading" :image-size="120" :description="keyword.trim() ? '未找到符合条件的分类' : '暂无分类数据'">
                <el-button v-if="keyword.trim()" size="small" @click="handleReset">清空搜索条件</el-button>
              </el-empty>
            </template>
          </el-table>
        </div>

        <div class="pager">
          <el-pagination
            v-model:current-page="pager.pageNum"
            v-model:page-size="pager.pageSize"
            :page-sizes="[10, 20, 30, 50]"
            layout="total, sizes, prev, pager, next"
            :total="filteredCategories.length"
            @size-change="pager.pageNum = 1"
            @current-change="pager.pageNum = pager.pageNum"
          />
        </div>

        <el-dialog
          v-model="dialogVisible"
          :title="isEdit ? '编辑分类' : '添加分类'"
          width="440px"
          :close-on-click-modal="false"
          @closed="handleDialogClosed"
        >
          <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
            <el-form-item label="分类名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入分类名称" maxlength="64" show-word-limit clearable></el-input>
            </el-form-item>
            <el-form-item label="排序值" prop="sort">
              <el-input-number v-model="form.sort" :min="0" :max="9999" :step="1" step-strictly></el-input-number>
              <span class="sort-hint">数值越小越靠前</span>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { createCategory, deleteCategory, getCategories, updateCategory } from '@/api/category'
import type { CategoryItem, CategoryPayload } from '@/api/category'
import { formatDateTime } from '@/utils/format'

const router = useRouter()

const categories = ref<CategoryItem[]>([])
const loading = ref(false)
const loadError = ref('')
const keyword = ref('')
const appliedKeyword = ref('')
const pager = reactive({ pageNum: 1, pageSize: 10 })

const filteredCategories = computed(() => {
  const kw = appliedKeyword.value.trim().toLowerCase()
  const list = kw
    ? categories.value.filter((item) => (item.name || '').toLowerCase().includes(kw))
    : categories.value
  return [...list].sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id)
})
const total = computed(() => filteredCategories.value.length)
const pagedCategories = computed(() => {
  const start = (pager.pageNum - 1) * pager.pageSize
  return filteredCategories.value.slice(start, start + pager.pageSize)
})

const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const isEdit = computed(() => editingId.value !== null)
const formRef = ref<FormInstance>()
const form = reactive<{ name: string; sort: number }>({ name: '', sort: 0 })

const validateName = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (!(value || '').trim()) {
    callback(new Error('请输入分类名称'))
  } else {
    callback()
  }
}
const rules: FormRules = {
  name: [{ required: true, validator: validateName, trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }],
}

const fetchCategories = async () => {
  loading.value = true
  loadError.value = ''
  try {
    categories.value = await getCategories()
    const maxPage = Math.max(1, Math.ceil(filteredCategories.value.length / pager.pageSize))
    if (pager.pageNum > maxPage) {
      pager.pageNum = maxPage
    }
  } catch (error) {
    categories.value = []
    loadError.value = (error as Error).message || '加载分类列表失败'
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  appliedKeyword.value = keyword.value
  pager.pageNum = 1
}

const handleReset = () => {
  keyword.value = ''
  appliedKeyword.value = ''
  pager.pageNum = 1
}

// 点击分类名称/图书种数，跳转到图书管理并按该分类筛选
const goBooks = (row: CategoryItem) => {
  router.push({ path: '/home/book', query: { categoryId: row.id } })
}

const openCreate = () => {
  editingId.value = null
  form.name = ''
  form.sort = 0
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const openEdit = (row: CategoryItem) => {
  editingId.value = row.id
  form.name = row.name || ''
  form.sort = row.sort ?? 0
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const handleDialogClosed = () => {
  editingId.value = null
  form.name = ''
  form.sort = 0
  formRef.value?.clearValidate()
}

const submitForm = async () => {
  if (!formRef.value || submitting.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    const payload: CategoryPayload = {
      name: form.name.trim(),
      sort: form.sort,
    }
    if (isEdit.value) {
      payload.id = editingId.value as number
      await updateCategory(payload)
      ElMessage.success('修改成功')
    } else {
      await createCategory(payload)
      ElMessage.success('添加成功')
      pager.pageNum = 1
    }
    dialogVisible.value = false
    fetchCategories()
  } catch (error) {
    ElMessage.error((error as Error).message || '操作失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const handleDeleteRow = (row: CategoryItem) => {
  const count = row.bookCount ?? 0
  const tip = count > 0
    ? `分类「${row.name}」下还有 ${count} 种图书，删除将被拒绝。确认继续尝试删除吗？`
    : `确认删除分类「${row.name}」吗？删除后不可恢复。`
  ElMessageBox.confirm(tip, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await deleteCategory(row.id)
      ElMessage.success('删除成功')
      if (pagedCategories.value.length === 1 && pager.pageNum > 1) {
        pager.pageNum -= 1
      }
      fetchCategories()
    } catch (error) {
      ElMessage.error((error as Error).message || '删除失败，请稍后重试')
    }
  }).catch(() => {
    // 取消删除
  })
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.layout-category{
    height: 100%;
    width: 100%;
    box-sizing: border-box;
    position: relative;
    display: flex;
    flex-direction: column;
    min-height: 0;
}
.header{
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    gap: 14px;
}
.page-head{
    flex: 0 0 44px;
    height: 44px;
    padding: 0 4px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
}
.page-title{
    display: flex;
    align-items: center;
    gap: 10px;
    min-width: 0;
}
.page-code{
    display: inline-flex;
    align-items: center;
    height: 26px;
    padding: 0 12px;
    background: #f3e9d2;
    border: 1px solid #eadfc6;
    border-radius: 999px;
    color: #7a6a48;
    font-family: Georgia, "Times New Roman", serif;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.06em;
    white-space: nowrap;
}
.page-title h2{
    margin: 0;
    font-family: "STKaiti", "KaiTi", "Microsoft YaHei", serif;
    font-size: 23px;
    font-weight: 700;
    line-height: 1.2;
    letter-spacing: 0.06em;
    color: #3a3a34;
    white-space: nowrap;
}
.page-en{
    margin-left: 2px;
    font-family: Georgia, "Times New Roman", serif;
    font-style: italic;
    font-size: 12.5px;
    letter-spacing: 0.04em;
    color: #9a9c92;
    white-space: nowrap;
}
.page-meta{
    display: flex;
    align-items: center;
    gap: 6px;
    height: 30px;
    padding: 0 14px;
    background: #f3e9d2;
    border: 1px solid #eadfc6;
    border-radius: 999px;
    font-size: 11px;
    font-weight: 500;
    letter-spacing: 0.04em;
    color: #8a7b5c;
    white-space: nowrap;
}
.page-meta b{
    font-family: Georgia, "Times New Roman", serif;
    font-size: 15px;
    font-weight: 700;
    color: #627858;
    line-height: 1;
}
.action-bar{
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 12px 14px;
    background: #f1f4ec;
    border: 1px solid #e6ece1;
    border-radius: 16px;
}
.toolbar{
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    flex: 1;
    min-width: 0;
}
.btn-add{
    flex: 0 0 auto;
    font-weight: 600;
    letter-spacing: 0.02em;
}
.btn-mark{
    margin-right: 5px;
    font-family: Georgia, "Times New Roman", serif;
    font-size: 16px;
    position: relative;
    top: -1px;
}
.table-wrap{
    flex: 1;
    min-height: 0;
    display: flex;
    position: relative;
}
.layout-category :deep(.el-table){
    flex: 1;
    width: 100%;
    border: 1px solid #ecede2;
    border-radius: 18px;
    overflow: hidden;
    box-shadow: 0 6px 18px rgba(98, 120, 88, 0.06);
}
.layout-category :deep(.el-table th.el-table__cell:first-child .cell),
.layout-category :deep(.el-table td.el-table__cell:first-child .cell){
    padding-left: 18px;
}
.layout-category :deep(.el-table .el-button){
    height: 30px;
    min-height: 30px;
    padding: 0 12px;
    font-size: 12px;
    font-weight: 500;
    border-radius: 10px;
    box-shadow: none;
}
.layout-category :deep(.el-table .el-button + .el-button){
    margin-left: 8px;
}
.layout-category :deep(.el-table__empty-block){
    min-height: 210px;
    background: #fcfbf6;
}
.cat-name{
    color: #3a3a34;
    font-weight: 600;
    letter-spacing: 0.02em;
}
.cat-link{
    cursor: pointer;
    transition: color 0.18s ease;
}
.cat-link:hover{
    color: #627858;
    text-decoration: underline;
}
.cat-count{
    cursor: pointer;
}
.sticker-tag{
    border-radius: 999px;
    font-weight: 600;
    min-width: 34px;
}
.sticker-tag.is-on{
    background: #e7efe3;
    border-color: #c9dac2;
    color: #4f6447;
}
.sticker-tag.is-off{
    background: #f7f0e2;
    border-color: #eadfc6;
    color: #8a7b5c;
}
.pager{
    flex: 0 0 34px;
    display: flex;
    align-items: center;
    justify-content: flex-end;
}
.load-error{
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    margin: 26px auto;
    padding: 22px 32px;
    background: #fdf6f3;
    border: 1px solid #e8cfc7;
    border-radius: 14px;
}
.sort-hint{
    margin-left: 10px;
    font-size: 12px;
    color: #9a9c92;
}
</style>
