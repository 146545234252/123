<template>
  <el-config-provider :locale="zhCn">
    <div class="layout-book">
      <div class="header">
        <div class="page-head">
          <div class="page-title">
            <span class="page-code">NCT-127 / 03</span>
            <span class="title-leaf" aria-hidden="true">
              <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M4 5.5c3-1 5.5-.6 8 1v12c-2.5-1.6-5-2-8-1v-12z" fill="#AFC2A9" />
                <path d="M20 5.5c-3-1-5.5-.6-8 1v12c2.5-1.6 5-2 8-1v-12z" fill="#627858" opacity=".8" />
              </svg>
            </span>
            <h2>图书管理</h2>
            <span class="page-en">Book Resources</span>
          </div>
          <div class="page-meta">
            <span>TOTAL</span>
            <b>{{ total }}</b>
            <span>BOOKS</span>
          </div>
        </div>

        <div class="stat-strip">
          <div class="stat-card">
            <span>图书种数</span>
            <p><b>{{ stats?.bookTypeCount ?? '-' }}</b><em>种</em></p>
          </div>
          <div class="stat-card">
            <span>总库存</span>
            <p><b>{{ stats?.totalStock ?? '-' }}</b><em>册</em></p>
          </div>
          <div class="stat-card">
            <span>可借库存</span>
            <p><b>{{ stats?.availableStock ?? '-' }}</b><em>册</em></p>
          </div>
          <div class="stat-card">
            <span>已借出</span>
            <p><b>{{ stats?.borrowedStock ?? '-' }}</b><em>册</em></p>
          </div>
          <div class="stat-card">
            <span>借阅中</span>
            <p><b>{{ stats?.borrowingCount ?? '-' }}</b><em>条</em></p>
          </div>
          <div class="stat-card" :class="{ warn: (stats?.overdueCount ?? 0) > 0 }">
            <span>逾期未还</span>
            <p><b>{{ stats?.overdueCount ?? '-' }}</b><em>条</em></p>
          </div>
        </div>

        <div class="action-bar">
          <div class="toolbar">
            <el-select v-model="query.searchField" style="width: 112px;">
              <el-option label="书名" value="title"></el-option>
              <el-option label="图书编号" value="bookNo"></el-option>
              <el-option label="作者" value="author"></el-option>
              <el-option label="ISBN" value="isbn"></el-option>
            </el-select>
            <el-input
              v-model="query.keyword"
              type="text"
              style="width: 190px;"
              :placeholder="keywordPlaceholder"
              clearable
              @keyup.enter="handleSearch"
            ></el-input>
            <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 130px;">
              <el-option
                v-for="item in categories"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              ></el-option>
            </el-select>
            <el-select v-model="query.stockState" placeholder="全部库存" clearable style="width: 122px;">
              <el-option label="有可借库存" :value="1"></el-option>
              <el-option label="已借完" :value="2"></el-option>
            </el-select>
            <el-button type="primary" :loading="loading" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </div>
          <div v-if="admin" class="action-right">
            <el-button @click="openImport">批量导入</el-button>
            <el-button type="success" class="btn-add" @click="openCreate">
              <span class="btn-mark">+</span>添加图书
            </el-button>
          </div>
        </div>

        <div class="table-wrap">
          <el-table
            v-loading="loading"
            element-loading-text="数据加载中..."
            border
            :data="books"
            height="100%"
          >
            <el-table-column label="图书编号" prop="bookNo" width="118"></el-table-column>
            <el-table-column label="书名" prop="title" min-width="170" show-overflow-tooltip></el-table-column>
            <el-table-column label="作者" prop="author" min-width="110" show-overflow-tooltip>
              <template #default="scope">{{ scope.row.author || '-' }}</template>
            </el-table-column>
            <el-table-column label="分类" prop="categoryName" width="100">
              <template #default="scope">{{ scope.row.categoryName || '未分类' }}</template>
            </el-table-column>
            <el-table-column label="总库存" prop="totalStock" width="78" align="center"></el-table-column>
            <el-table-column label="可借库存" width="92" align="center">
              <template #default="scope">
                <el-tag class="sticker-tag" :class="scope.row.availableStock > 0 ? 'is-on' : 'is-off'">
                  {{ scope.row.availableStock }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" :width="admin ? 292 : 168">
              <template #default="scope">
                <el-button @click="goDetail(scope.row)">详情</el-button>
                <el-button
                  type="primary"
                  :disabled="scope.row.availableStock <= 0"
                  @click="handleBorrowRow(scope.row)"
                >借阅</el-button>
                <template v-if="admin">
                  <el-button type="warning" @click="openEdit(scope.row)">编辑</el-button>
                  <el-button @click="handleDeleteRow(scope.row)">删除</el-button>
                </template>
              </template>
            </el-table-column>
            <template #empty>
              <div v-if="!loading && loadError" class="load-error">
                <el-text type="danger">{{ loadError }}</el-text>
                <el-button type="primary" size="small" @click="fetchBooks">重新加载</el-button>
              </div>
              <el-empty v-else-if="!loading" :image-size="130" :description="hasFilter ? '未找到符合条件的图书' : '暂无图书数据'">
                <el-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</el-button>
              </el-empty>
            </template>
          </el-table>
        </div>

        <div class="pager">
          <el-pagination
            v-model:current-page="pager.pageNum"
            v-model:page-size="pager.pageSize"
            :page-sizes="[10, 20, 30, 40]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>

        <!-- 新增 / 编辑图书弹窗 -->
        <el-dialog
          v-model="dialogVisible"
          :title="isEdit ? '编辑图书' : '添加图书'"
          width="560px"
          :close-on-click-modal="false"
          @closed="handleDialogClosed"
        >
          <el-form
            ref="formRef"
            v-loading="detailLoading"
            :model="form"
            :rules="rules"
            label-width="86px"
            class="book-form"
          >
            <el-form-item label="图书编号" prop="bookNo">
              <el-input v-model="form.bookNo" placeholder="请输入图书编号，如 BK-0009" maxlength="32" clearable></el-input>
            </el-form-item>
            <el-form-item label="书名" prop="title">
              <el-input v-model="form.title" placeholder="请输入书名" maxlength="128" clearable></el-input>
            </el-form-item>
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" maxlength="64" clearable></el-input>
            </el-form-item>
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="form.publisher" placeholder="请输入出版社" maxlength="128" clearable></el-input>
            </el-form-item>
            <el-form-item label="ISBN" prop="isbn">
              <el-input v-model="form.isbn" placeholder="请输入 ISBN" maxlength="32" clearable></el-input>
            </el-form-item>
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
                <el-option
                  v-for="item in categories"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                ></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="总库存" prop="totalStock">
              <div class="stock-field">
                <el-input-number v-model="form.totalStock" :min="0" :max="99999" :step="1" step-strictly></el-input-number>
                <span v-if="isEdit" class="stock-hint">
                  已借出 {{ editBorrowed }} 册，保存后可借库存为 {{ editAvailable }} 册
                </span>
              </div>
            </el-form-item>
            <el-form-item label="封面地址" prop="cover">
              <el-input v-model="form.cover" placeholder="可选，封面图片地址" maxlength="255" clearable></el-input>
            </el-form-item>
            <el-form-item label="简介" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="可选"></el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
          </template>
        </el-dialog>

        <!-- Excel 批量导入弹窗 -->
        <el-dialog
          v-model="importVisible"
          title="Excel 批量导入"
          width="540px"
          :close-on-click-modal="false"
          @closed="resetImport"
        >
          <div class="import-body">
            <div class="import-tip">
              <p>1. 请按模板表头填写：图书编号、书名、作者、出版社、ISBN、分类、总库存、简介。</p>
              <p>2. 图书编号不可重复，分类需为已存在分类；失败行会逐行提示，不影响其它行导入。</p>
              <p>3. 仅支持 xls、xlsx 格式，文件大小不超过 2MB。</p>
              <a href="javascript:void(0)" class="tpl-link" @click="handleDownloadTemplate">下载导入模板</a>
            </div>
            <div class="import-picker">
              <el-upload
                :auto-upload="false"
                :show-file-list="false"
                accept=".xlsx,.xls"
                :on-change="handleFileChange"
              >
                <el-button type="primary" plain>选择 Excel 文件</el-button>
              </el-upload>
              <span class="file-name">{{ importFileName || '未选择文件' }}</span>
            </div>
            <div v-if="importResult" class="import-result">
              <div class="result-summary">
                共 {{ importResult.total }} 行：成功 <b>{{ importResult.successCount }}</b> 行，失败
                <b class="fail">{{ importResult.failCount }}</b> 行
              </div>
              <ul v-if="importResult.errors.length" class="result-errors">
                <li v-for="(item, idx) in importResult.errors" :key="idx">{{ item }}</li>
              </ul>
            </div>
          </div>
          <template #footer>
            <el-button @click="importVisible = false">关闭</el-button>
            <el-button type="primary" :loading="importing" @click="submitImport">开始导入</el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadFile } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import {
  createBook,
  deleteBook,
  downloadBookTemplate,
  getBookStatistics,
  getBooks,
  getBookDetail,
  importBooks,
  updateBook,
} from '@/api/book'
import type { BookImportResult, BookItem, BookPayload, BookQuery, BookStatistics } from '@/api/book'
import { getCategories } from '@/api/category'
import type { CategoryItem } from '@/api/category'
import { borrowBook } from '@/api/borrow'
import { isAdminUser } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const admin = isAdminUser()

// 列表数据
const books = ref<BookItem[]>([])
const total = ref(0)
const loading = ref(false)
const loadError = ref('')
const categories = ref<CategoryItem[]>([])
const stats = ref<BookStatistics | null>(null)

// 分页与查询条件
const pager = reactive({
  pageNum: 1,
  pageSize: 10,
})
const query = reactive<{
  searchField: 'title' | 'bookNo' | 'author' | 'isbn'
  keyword: string
  categoryId: number | undefined
  stockState: number | undefined
}>({
  searchField: 'title',
  keyword: '',
  categoryId: undefined,
  stockState: undefined,
})
const hasFilter = computed(
  () =>
    Boolean(query.keyword.trim()) ||
    typeof query.categoryId === 'number' ||
    typeof query.stockState === 'number'
)
const keywordPlaceholder = computed(() => {
  const map: Record<string, string> = {
    title: '请输入书名',
    bookNo: '请输入图书编号',
    author: '请输入作者',
    isbn: '请输入 ISBN',
  }
  return map[query.searchField] || '请输入关键字'
})

// 新增 / 编辑弹窗
const dialogVisible = ref(false)
const detailLoading = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const editBorrowed = ref(0)
const isEdit = computed(() => editingId.value !== null)
const editAvailable = computed(() => Math.max(0, form.totalStock - editBorrowed.value))
const formRef = ref<FormInstance>()
const form = reactive<{
  bookNo: string
  title: string
  author: string
  publisher: string
  isbn: string
  categoryId: number | undefined
  totalStock: number
  cover: string
  description: string
}>({
  bookNo: '',
  title: '',
  author: '',
  publisher: '',
  isbn: '',
  categoryId: undefined,
  totalStock: 1,
  cover: '',
  description: '',
})

const requiredText = (label: string) => {
  return (_rule: unknown, value: string, callback: (error?: Error) => void) => {
    if (!(value || '').trim()) {
      callback(new Error(`请输入${label}`))
    } else {
      callback()
    }
  }
}

const rules: FormRules = {
  bookNo: [{ required: true, validator: requiredText('图书编号'), trigger: 'blur' }],
  title: [{ required: true, validator: requiredText('书名'), trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择图书分类', trigger: 'change' }],
  totalStock: [{ required: true, message: '请输入总库存', trigger: 'change' }],
}

// 导入弹窗
const importVisible = ref(false)
const importing = ref(false)
const importFile = ref<File | null>(null)
const importFileName = ref('')
const importResult = ref<BookImportResult | null>(null)

// 拼接查询参数，空值不传给后端
const buildQuery = (): BookQuery => {
  const params: BookQuery = {
    page: pager.pageNum,
    pageSize: pager.pageSize,
  }
  const keyword = query.keyword.trim()
  if (keyword) {
    params.searchField = query.searchField
    params.keyword = keyword
  }
  if (typeof query.categoryId === 'number') {
    params.categoryId = query.categoryId
  }
  if (typeof query.stockState === 'number') {
    params.stockState = query.stockState
  }
  return params
}

const fetchBooks = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const data = await getBooks(buildQuery())
    books.value = data.rows || []
    total.value = Number(data.total) || 0
    // 删除后当前页已无数据时自动回退到最后一页
    if (books.value.length === 0 && total.value > 0 && pager.pageNum > 1) {
      pager.pageNum = Math.max(1, Math.ceil(total.value / pager.pageSize))
      await fetchBooks()
    }
  } catch (error) {
    books.value = []
    total.value = 0
    loadError.value = (error as Error).message || '加载图书列表失败'
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    categories.value = await getCategories()
  } catch {
    categories.value = []
  }
}

const fetchStats = async () => {
  try {
    stats.value = await getBookStatistics()
  } catch {
    // 统计失败不阻塞列表展示
  }
}

const handleSearch = () => {
  pager.pageNum = 1
  fetchBooks()
}

const handleReset = () => {
  query.searchField = 'title'
  query.keyword = ''
  query.categoryId = undefined
  query.stockState = undefined
  pager.pageNum = 1
  fetchBooks()
}

const handleSizeChange = (val: number) => {
  pager.pageSize = val
  pager.pageNum = 1
  fetchBooks()
}

const handleCurrentChange = () => {
  fetchBooks()
}

const goDetail = (row: BookItem) => {
  router.push(`/home/book/${row.id}`)
}

// 借阅（登录用户均可，操作人由后端按请求头识别）
const handleBorrowRow = (row: BookItem) => {
  if (row.availableStock <= 0) {
    ElMessage.warning('该图书暂无可借库存')
    return
  }
  ElMessageBox.confirm(
    `确认借阅《${row.title}》吗？借期 30 天，请按时归还。`,
    '借阅确认',
    {
      confirmButtonText: '借阅',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(async () => {
    try {
      await borrowBook(row.id)
      ElMessage.success('借阅成功')
      fetchBooks()
      fetchStats()
    } catch (error) {
      ElMessage.error((error as Error).message || '借阅失败，请稍后重试')
      fetchBooks()
      fetchStats()
    }
  }).catch(() => {
    // 取消借阅
  })
}

// 删除图书（管理员，二次确认）
const handleDeleteRow = (row: BookItem) => {
  ElMessageBox.confirm(
    `确认删除图书《${row.title}》（${row.bookNo}）吗？删除后不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await deleteBook(row.id)
      ElMessage.success('删除成功')
      if (books.value.length === 1 && pager.pageNum > 1) {
        pager.pageNum -= 1
      }
      fetchBooks()
      fetchStats()
    } catch (error) {
      ElMessage.error((error as Error).message || '删除失败，请稍后重试')
    }
  }).catch(() => {
    // 取消删除
  })
}

const resetFormData = () => {
  form.bookNo = ''
  form.title = ''
  form.author = ''
  form.publisher = ''
  form.isbn = ''
  form.categoryId = undefined
  form.totalStock = 1
  form.cover = ''
  form.description = ''
  editBorrowed.value = 0
}

const openCreate = () => {
  editingId.value = null
  resetFormData()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const openEdit = async (row: BookItem) => {
  editingId.value = row.id
  resetFormData()
  form.bookNo = row.bookNo || ''
  form.title = row.title || ''
  form.author = row.author || ''
  form.publisher = row.publisher || ''
  form.isbn = row.isbn || ''
  form.categoryId = row.categoryId
  form.totalStock = row.totalStock ?? 0
  form.cover = row.cover || ''
  form.description = row.description || ''
  editBorrowed.value = Math.max(0, (row.totalStock ?? 0) - (row.availableStock ?? 0))
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
  detailLoading.value = true
  try {
    const detail = await getBookDetail(row.id)
    if (editingId.value !== row.id) {
      return
    }
    form.bookNo = detail.bookNo || ''
    form.title = detail.title || ''
    form.author = detail.author || ''
    form.publisher = detail.publisher || ''
    form.isbn = detail.isbn || ''
    form.categoryId = detail.categoryId
    form.totalStock = detail.totalStock ?? 0
    form.cover = detail.cover || ''
    form.description = detail.description || ''
    editBorrowed.value = Math.max(0, (detail.totalStock ?? 0) - (detail.availableStock ?? 0))
  } catch (error) {
    ElMessage.error((error as Error).message || '获取图书详情失败')
  } finally {
    detailLoading.value = false
  }
}

const handleDialogClosed = () => {
  editingId.value = null
  resetFormData()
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
    const payload: BookPayload = {
      bookNo: form.bookNo.trim(),
      title: form.title.trim(),
      author: form.author.trim(),
      publisher: form.publisher.trim(),
      isbn: form.isbn.trim(),
      categoryId: form.categoryId as number,
      totalStock: form.totalStock,
      cover: form.cover.trim(),
      description: form.description.trim(),
    }
    if (isEdit.value) {
      payload.id = editingId.value as number
      await updateBook(payload)
      ElMessage.success('修改成功')
    } else {
      await createBook(payload)
      ElMessage.success('添加成功')
      pager.pageNum = 1
    }
    dialogVisible.value = false
    fetchBooks()
    fetchStats()
  } catch (error) {
    ElMessage.error((error as Error).message || '操作失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// ---------- Excel 批量导入 ----------
const openImport = () => {
  importVisible.value = true
}

const resetImport = () => {
  importFile.value = null
  importFileName.value = ''
  importResult.value = null
  importing.value = false
}

const handleFileChange = (uploadFile: UploadFile) => {
  const raw = uploadFile.raw
  importResult.value = null
  if (!raw) {
    importFile.value = null
    importFileName.value = ''
    return
  }
  if (!/\.(xlsx|xls)$/i.test(raw.name)) {
    ElMessage.warning('仅支持 xls、xlsx 格式的 Excel 文件')
    importFile.value = null
    importFileName.value = ''
    return
  }
  if (raw.size > 2 * 1024 * 1024) {
    ElMessage.warning('文件大小不能超过 2MB')
    importFile.value = null
    importFileName.value = ''
    return
  }
  importFile.value = raw
  importFileName.value = raw.name
}

const submitImport = async () => {
  if (importing.value) {
    return
  }
  if (!importFile.value) {
    ElMessage.warning('请先选择 Excel 文件')
    return
  }
  importing.value = true
  try {
    const result = await importBooks(importFile.value)
    importResult.value = result
    if (result.successCount > 0) {
      ElMessage.success(`成功导入 ${result.successCount} 条图书`)
      pager.pageNum = 1
      fetchBooks()
      fetchStats()
    } else {
      ElMessage.warning('没有成功导入的数据，请查看失败原因')
    }
  } catch (error) {
    ElMessage.error((error as Error).message || '导入失败，请稍后重试')
  } finally {
    importing.value = false
  }
}

const handleDownloadTemplate = async () => {
  try {
    const blob = await downloadBookTemplate()
    if (blob.type.includes('json')) {
      const text = await blob.text()
      let message = '模板下载失败，请稍后重试'
      try {
        const obj = JSON.parse(text)
        if (obj && typeof obj.message === 'string' && obj.message) {
          message = obj.message
        }
      } catch {
        // 使用默认提示
      }
      throw new Error(message)
    }
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '图书导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error((error as Error).message || '模板下载失败，请稍后重试')
  }
}

onMounted(() => {
  // 支持从分类管理页点击分类跳转过来，自动按该分类筛选
  const rawCategoryId = route.query.categoryId
  const categoryValue = Array.isArray(rawCategoryId) ? rawCategoryId[0] : rawCategoryId
  const categoryId = Number(categoryValue)
  if (categoryValue && Number.isFinite(categoryId)) {
    query.categoryId = categoryId
  }
  fetchCategories()
  fetchStats()
  fetchBooks()
})
</script>

<style scoped>
.layout-book{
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
    gap: 12px;
    padding: 0;
    box-sizing: border-box;
}

/* ---------- 页头 ---------- */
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
.title-leaf{
    width: 24px;
    height: 24px;
    flex: 0 0 24px;
    display: inline-flex;
}
.title-leaf svg{
    width: 100%;
    height: 100%;
    display: block;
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
    letter-spacing: 0.02em;
    line-height: 1;
}

/* ---------- 统计卡片 ---------- */
.stat-strip{
    flex: 0 0 auto;
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    gap: 10px;
}
.stat-card{
    padding: 9px 13px;
    background: #faf8f0;
    border: 1px solid #eceee2;
    border-radius: 14px;
    box-shadow: 0 3px 10px rgba(98, 120, 88, 0.05);
    min-width: 0;
}
.stat-card span{
    display: block;
    font-size: 11px;
    letter-spacing: 0.04em;
    color: #8e9086;
    margin-bottom: 4px;
    white-space: nowrap;
}
.stat-card p{
    margin: 0;
    display: flex;
    align-items: baseline;
    gap: 4px;
}
.stat-card b{
    font-family: Georgia, "Times New Roman", serif;
    font-size: 19px;
    line-height: 1;
    color: #43563d;
}
.stat-card em{
    font-style: normal;
    font-size: 11px;
    color: #9da096;
}
.stat-card.warn b{
    color: #b96a5c;
}

/* ---------- 操作栏 ---------- */
.action-bar{
    position: relative;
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
.action-right{
    display: flex;
    align-items: center;
    gap: 10px;
    flex: 0 0 auto;
}
.btn-add{
    font-weight: 600;
    letter-spacing: 0.02em;
}
.btn-mark{
    margin-right: 5px;
    font-family: Georgia, "Times New Roman", serif;
    font-size: 16px;
    font-weight: 500;
    line-height: 1;
    position: relative;
    top: -1px;
    color: inherit;
}

/* ---------- 表格 ---------- */
.table-wrap{
    flex: 1;
    min-height: 0;
    display: flex;
    position: relative;
}
.layout-book :deep(.el-table){
    flex: 1;
    width: 100%;
    border: 1px solid #ecede2;
    border-radius: 18px;
    overflow: hidden;
    box-shadow: 0 6px 18px rgba(98, 120, 88, 0.06);
}
.layout-book :deep(.el-table__inner-wrapper){
    border-radius: 17px;
}
.layout-book :deep(.el-table th.el-table__cell:first-child .cell),
.layout-book :deep(.el-table td.el-table__cell:first-child .cell){
    padding-left: 18px;
}
.layout-book :deep(.el-table th.el-table__cell:last-child .cell),
.layout-book :deep(.el-table td.el-table__cell:last-child .cell){
    padding-right: 16px;
}
.layout-book :deep(.el-table td.el-table__cell:nth-child(2) .cell){
    color: #3a3a34;
    font-weight: 600;
    letter-spacing: 0.01em;
}
.layout-book :deep(.el-table .el-button){
    height: 30px;
    min-height: 30px;
    padding: 0 11px;
    font-size: 12px;
    font-weight: 500;
    border-radius: 10px;
    box-shadow: none;
}
.layout-book :deep(.el-table .el-button + .el-button){
    margin-left: 7px;
}
.layout-book :deep(.el-table .el-button:not(.el-button--warning):not(.el-button--primary):hover){
    background: #f7ece7;
    color: #a45e50;
    border-color: #e2bdb2;
}
.layout-book :deep(.el-table__empty-block){
    min-height: 210px;
    background: #fcfbf6;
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
    background: #f7ece7;
    border-color: #e2cdc5;
    color: #a45e50;
}

/* ---------- 分页 ---------- */
.pager{
    flex: 0 0 34px;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding-top: 2px;
}
.load-error{
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    width: fit-content;
    margin: 26px auto;
    padding: 22px 32px;
    background: #fdf6f3;
    border: 1px solid #e8cfc7;
    border-radius: 14px;
}

/* ---------- 表单与导入 ---------- */
.book-form{
    padding-right: 8px;
}
.stock-field{
    display: flex;
    flex-direction: column;
    gap: 4px;
}
.stock-hint{
    font-size: 12px;
    line-height: 1.4;
    color: #8e9086;
}
.import-body{
    display: flex;
    flex-direction: column;
    gap: 14px;
}
.import-tip{
    padding: 12px 14px;
    background: #f4f7f1;
    border: 1px dashed #d6e0cf;
    border-radius: 12px;
    font-size: 12.5px;
    line-height: 1.7;
    color: #6f7469;
}
.import-tip p{
    margin: 0;
}
.import-tip .tpl-link{
    display: inline-block;
    margin-top: 4px;
    padding-bottom: 1px;
    font-size: 12.5px;
    font-weight: 600;
    color: #4f6447;
    text-decoration: none;
    border-bottom: 1px dashed #9db199;
    cursor: pointer;
}
.import-tip .tpl-link:hover{
    color: #627858;
    border-bottom-style: solid;
}
.import-picker{
    display: flex;
    align-items: center;
    gap: 12px;
}
.file-name{
    font-size: 12.5px;
    color: #7a7973;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.import-result{
    padding: 12px 14px;
    background: #faf8f0;
    border: 1px solid #eceee2;
    border-radius: 12px;
    font-size: 12.5px;
    color: #5f6359;
}
.result-summary b{
    color: #4f6447;
    font-size: 14px;
}
.result-summary b.fail{
    color: #b96a5c;
}
.result-errors{
    margin: 8px 0 0;
    padding-left: 18px;
    max-height: 150px;
    overflow: auto;
    color: #a45e50;
    line-height: 1.7;
}

@media (max-width: 1100px) {
    .stat-strip{
        grid-template-columns: repeat(3, minmax(0, 1fr));
    }
    .action-bar{
        flex-wrap: wrap;
    }
}
@media (max-width: 640px) {
    .stat-strip{
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
    .page-en{
        display: none;
    }
}
</style>
