<template>
  <el-config-provider :locale="zhCn">
    <div class="layout-borrow">
      <div class="header">
        <div class="page-head">
          <div class="page-title">
            <span class="page-code">NCT-127 / 05</span>
            <h2>借阅记录</h2>
            <span class="page-en">Borrow Records</span>
          </div>
          <div class="page-meta">
            <span>TOTAL</span>
            <b>{{ total }}</b>
            <span>RECORDS</span>
            <em v-if="!admin" class="scope-tag">仅我的记录</em>
          </div>
        </div>

        <div class="action-bar">
          <div class="toolbar">
            <el-select v-model="query.searchField" style="width: 112px;">
              <el-option label="书名" value="bookTitle"></el-option>
              <el-option label="图书编号" value="bookNo"></el-option>
              <el-option v-if="admin" label="借阅人" value="username"></el-option>
            </el-select>
            <el-input
              v-model="query.keyword"
              type="text"
              style="width: 200px;"
              :placeholder="keywordPlaceholder"
              clearable
              @keyup.enter="handleSearch"
            ></el-input>
            <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px;">
              <el-option label="借阅中" :value="1"></el-option>
              <el-option label="已归还" :value="2"></el-option>
            </el-select>
            <el-select v-model="query.overdue" placeholder="逾期情况" clearable style="width: 120px;">
              <el-option label="未逾期" :value="0"></el-option>
              <el-option label="已逾期" :value="1"></el-option>
            </el-select>
            <el-button type="primary" :loading="loading" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </div>
        </div>

        <div class="table-wrap">
          <el-table
            v-loading="loading"
            element-loading-text="数据加载中..."
            border
            :data="records"
            height="100%"
          >
            <el-table-column label="借阅人" prop="username" width="132" show-overflow-tooltip></el-table-column>
            <el-table-column label="图书编号" prop="bookNo" width="112"></el-table-column>
            <el-table-column label="书名" prop="bookTitle" min-width="150" show-overflow-tooltip></el-table-column>
            <el-table-column label="借出时间" width="152">
              <template #default="scope">{{ formatDateTime(scope.row.borrowTime) }}</template>
            </el-table-column>
            <el-table-column label="应还时间" width="152">
              <template #default="scope">{{ formatDateTime(scope.row.dueTime) }}</template>
            </el-table-column>
            <el-table-column label="归还时间" width="152">
              <template #default="scope">{{ formatDateTime(scope.row.returnTime) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="92" align="center">
              <template #default="scope">
                <el-tag class="sticker-tag" :class="scope.row.status === 1 ? 'is-borrowing' : 'is-returned'">
                  {{ scope.row.status === 1 ? '借阅中' : '已归还' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="逾期" width="116" align="center">
              <template #default="scope">
                <el-tag v-if="scope.row.overdue === 1" class="sticker-tag" :class="scope.row.status === 1 ? 'is-overdue' : 'is-overdue-done'">
                  {{ scope.row.status === 1 ? `逾期 ${scope.row.overdueDays ?? 0} 天` : `曾逾期 ${scope.row.overdueDays ?? 0} 天` }}
                </el-tag>
                <span v-else class="normal-text">未逾期</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="104" align="center">
              <template #default="scope">
                <el-button
                  v-if="scope.row.status === 1"
                  type="primary"
                  @click="handleReturnRow(scope.row)"
                >归还</el-button>
                <span v-else class="normal-text">已完成</span>
              </template>
            </el-table-column>
            <template #empty>
              <div v-if="!loading && loadError" class="load-error">
                <el-text type="danger">{{ loadError }}</el-text>
                <el-button type="primary" size="small" @click="fetchRecords">重新加载</el-button>
              </div>
              <el-empty v-else-if="!loading" :image-size="120" :description="hasFilter ? '未找到符合条件的借阅记录' : '暂无借阅记录'">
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
      </div>
    </div>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { getBorrowRecords, returnBook } from '@/api/borrow'
import type { BorrowQuery, BorrowRecordItem } from '@/api/borrow'
import { isAdminUser } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'

const admin = isAdminUser()

const records = ref<BorrowRecordItem[]>([])
const total = ref(0)
const loading = ref(false)
const loadError = ref('')

const pager = reactive({
  pageNum: 1,
  pageSize: 10,
})
const query = reactive<{
  searchField: 'bookTitle' | 'bookNo' | 'username'
  keyword: string
  status: number | undefined
  overdue: number | undefined
}>({
  searchField: 'bookTitle',
  keyword: '',
  status: undefined,
  overdue: undefined,
})

const hasFilter = computed(
  () =>
    Boolean(query.keyword.trim()) ||
    typeof query.status === 'number' ||
    typeof query.overdue === 'number'
)
const keywordPlaceholder = computed(() => {
  if (query.searchField === 'bookNo') {
    return '请输入图书编号'
  }
  if (query.searchField === 'username') {
    return '请输入借阅人账号'
  }
  return '请输入书名'
})

const buildQuery = (): BorrowQuery => {
  const params: BorrowQuery = {
    page: pager.pageNum,
    pageSize: pager.pageSize,
  }
  const keyword = query.keyword.trim()
  if (keyword) {
    params.searchField = query.searchField
    params.keyword = keyword
  }
  if (typeof query.status === 'number') {
    params.status = query.status
  }
  if (typeof query.overdue === 'number') {
    params.overdue = query.overdue
  }
  return params
}

const fetchRecords = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const data = await getBorrowRecords(buildQuery())
    records.value = data.rows || []
    total.value = Number(data.total) || 0
    if (records.value.length === 0 && total.value > 0 && pager.pageNum > 1) {
      pager.pageNum = Math.max(1, Math.ceil(total.value / pager.pageSize))
      await fetchRecords()
    }
  } catch (error) {
    records.value = []
    total.value = 0
    loadError.value = (error as Error).message || '加载借阅记录失败'
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pager.pageNum = 1
  fetchRecords()
}

const handleReset = () => {
  query.searchField = 'bookTitle'
  query.keyword = ''
  query.status = undefined
  query.overdue = undefined
  pager.pageNum = 1
  fetchRecords()
}

const handleSizeChange = (val: number) => {
  pager.pageSize = val
  pager.pageNum = 1
  fetchRecords()
}

const handleCurrentChange = () => {
  fetchRecords()
}

const handleReturnRow = (row: BorrowRecordItem) => {
  if (row.status !== 1) {
    return
  }
  const overdueTip = row.overdue === 1 ? `该记录已逾期 ${row.overdueDays ?? 0} 天，请确认。` : ''
  ElMessageBox.confirm(
    `确认归还《${row.bookTitle}》（借阅人：${row.username}）吗？${overdueTip}`,
    '归还确认',
    {
      confirmButtonText: '确认归还',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(async () => {
    try {
      await returnBook(row.id)
      ElMessage.success('归还成功')
      fetchRecords()
    } catch (error) {
      ElMessage.error((error as Error).message || '归还失败，请稍后重试')
      fetchRecords()
    }
  }).catch(() => {
    // 取消归还
  })
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.layout-borrow{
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
.scope-tag{
    font-style: normal;
    margin-left: 4px;
    padding-left: 8px;
    border-left: 1px dashed #d9cba9;
    color: #a08d68;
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
.table-wrap{
    flex: 1;
    min-height: 0;
    display: flex;
    position: relative;
}
.layout-borrow :deep(.el-table){
    flex: 1;
    width: 100%;
    border: 1px solid #ecede2;
    border-radius: 18px;
    overflow: hidden;
    box-shadow: 0 6px 18px rgba(98, 120, 88, 0.06);
}
.layout-borrow :deep(.el-table th.el-table__cell:first-child .cell),
.layout-borrow :deep(.el-table td.el-table__cell:first-child .cell){
    padding-left: 18px;
}
.layout-borrow :deep(.el-table td.el-table__cell:nth-child(3) .cell){
    color: #3a3a34;
    font-weight: 600;
}
.layout-borrow :deep(.el-table .el-button){
    height: 30px;
    min-height: 30px;
    padding: 0 12px;
    font-size: 12px;
    font-weight: 500;
    border-radius: 10px;
    box-shadow: none;
}
.layout-borrow :deep(.el-table__empty-block){
    min-height: 210px;
    background: #fcfbf6;
}
.sticker-tag{
    border-radius: 999px;
    font-weight: 600;
}
.sticker-tag.is-borrowing{
    background: #f8f2e4;
    border-color: #eadfc6;
    color: #8a6d34;
}
.sticker-tag.is-returned{
    background: #e7efe3;
    border-color: #c9dac2;
    color: #4f6447;
}
.sticker-tag.is-overdue{
    background: #f7ece7;
    border-color: #e2bdb2;
    color: #b96a5c;
}
.sticker-tag.is-overdue-done{
    background: #faf4f1;
    border-color: #eedad4;
    color: #b0857b;
}
.normal-text{
    font-size: 12.5px;
    color: #a0a399;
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
</style>
