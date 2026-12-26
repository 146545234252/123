<template>
  <el-config-provider :locale="zhCn">
    <div class="layout-detail">
      <div class="header">
        <div class="page-head">
          <div class="page-title">
            <span class="page-code">NCT-127 / 03-D</span>
            <h2>图书详情</h2>
            <span class="page-en">Book Detail</span>
          </div>
          <div class="head-actions">
            <el-button @click="goBack">返回列表</el-button>
            <el-button type="primary" :loading="loading" @click="reloadAll">刷新</el-button>
          </div>
        </div>

        <div v-if="loading && !book" class="state-box">
          <el-icon class="is-loading state-icon"><Loading /></el-icon>
          <p>正在加载图书信息...</p>
        </div>

        <div v-else-if="loadError && !book" class="state-box error">
          <el-icon class="state-icon"><WarningFilled /></el-icon>
          <p>{{ loadError }}</p>
          <div class="state-actions">
            <el-button type="primary" @click="reloadAll">重新加载</el-button>
            <el-button @click="goBack">返回列表</el-button>
          </div>
        </div>

        <template v-else-if="book">
          <div class="info-card">
            <div class="cover-box">
              <img v-if="coverUrl && !coverError" :src="coverUrl" class="cover-img" alt="封面" @error="coverError = true" />
              <div v-else class="cover-fallback">
                <span class="cover-mark">BOOK</span>
                <b>{{ (book.title || '书').slice(0, 1) }}</b>
                <em>{{ book.bookNo }}</em>
              </div>
            </div>

            <div class="info-main">
              <div class="info-top">
                <div class="title-wrap">
                  <h3>{{ book.title }}</h3>
                  <div class="tag-row">
                    <el-tag class="sticker-tag is-cat">{{ book.categoryName || '未分类' }}</el-tag>
                    <el-tag class="sticker-tag" :class="stockClass">
                      {{ stockText }}
                    </el-tag>
                  </div>
                </div>
                <div class="borrow-box">
                  <div class="stock-num">
                    <span>可借库存</span>
                    <b :class="{ empty: book.availableStock <= 0 }">{{ book.availableStock }}</b>
                    <em>/ {{ book.totalStock }} 册</em>
                  </div>
                  <el-button
                    type="primary"
                    class="borrow-btn"
                    :disabled="book.availableStock <= 0"
                    :loading="borrowing"
                    @click="handleBorrow"
                  >{{ book.availableStock > 0 ? '借阅本书' : '暂无库存' }}</el-button>
                </div>
              </div>

              <div class="meta-grid">
                <div class="meta-item">
                  <span>图书编号</span>
                  <b>{{ book.bookNo }}</b>
                </div>
                <div class="meta-item">
                  <span>作者</span>
                  <b>{{ book.author || '-' }}</b>
                </div>
                <div class="meta-item">
                  <span>出版社</span>
                  <b>{{ book.publisher || '-' }}</b>
                </div>
                <div class="meta-item">
                  <span>ISBN</span>
                  <b>{{ book.isbn || '-' }}</b>
                </div>
                <div class="meta-item">
                  <span>总库存</span>
                  <b>{{ book.totalStock }} 册</b>
                </div>
                <div class="meta-item">
                  <span>已借出</span>
                  <b>{{ borrowedCount }} 册</b>
                </div>
                <div class="meta-item">
                  <span>创建时间</span>
                  <b>{{ formatDateTime(book.createTime) }}</b>
                </div>
                <div class="meta-item">
                  <span>更新时间</span>
                  <b>{{ formatDateTime(book.updateTime) }}</b>
                </div>
              </div>

              <div class="desc-box">
                <span>简介</span>
                <p>{{ book.description || '暂无简介' }}</p>
              </div>
            </div>
          </div>

          <div class="record-panel">
            <div class="panel-head">
              <div class="panel-title">
                <span>{{ admin ? '借阅记录' : '我的借阅记录' }}</span>
                <b>{{ recordsTotal }}</b>
              </div>
              <div class="panel-tip">{{ admin ? '展示本书全部借阅流水，可代为归还' : '仅展示本人借阅本书的记录' }}</div>
            </div>

            <div class="table-wrap">
              <el-table
                v-loading="recordsLoading"
                element-loading-text="加载借阅记录中..."
                border
                :data="records"
                height="100%"
              >
                <el-table-column label="借阅人" prop="username" width="130" show-overflow-tooltip></el-table-column>
                <el-table-column label="借出时间" width="150">
                  <template #default="scope">{{ formatDateTime(scope.row.borrowTime) }}</template>
                </el-table-column>
                <el-table-column label="应还时间" width="150">
                  <template #default="scope">{{ formatDateTime(scope.row.dueTime) }}</template>
                </el-table-column>
                <el-table-column label="归还时间" width="150">
                  <template #default="scope">{{ formatDateTime(scope.row.returnTime) }}</template>
                </el-table-column>
                <el-table-column label="状态" width="96" align="center">
                  <template #default="scope">
                    <el-tag class="sticker-tag" :class="scope.row.status === 1 ? 'is-borrowing' : 'is-returned'">
                      {{ scope.row.status === 1 ? '借阅中' : '已归还' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="逾期" width="120" align="center">
                  <template #default="scope">
                    <el-tag v-if="scope.row.overdue === 1" class="sticker-tag is-overdue">
                      {{ scope.row.status === 1 ? `逾期 ${scope.row.overdueDays ?? 0} 天` : `曾逾期 ${scope.row.overdueDays ?? 0} 天` }}
                    </el-tag>
                    <span v-else class="normal-text">未逾期</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" min-width="96" align="center">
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
                  <div v-if="recordsError" class="load-error">
                    <el-text type="danger">{{ recordsError }}</el-text>
                    <el-button type="primary" size="small" @click="fetchRecords">重新加载</el-button>
                  </div>
                  <el-empty v-else-if="!recordsLoading" :image-size="90" description="暂无借阅记录"></el-empty>
                </template>
              </el-table>
            </div>

            <div class="pager">
              <el-pagination
                v-model:current-page="pager.pageNum"
                v-model:page-size="pager.pageSize"
                :page-sizes="[5, 10, 20]"
                layout="total, sizes, prev, pager, next"
                :total="recordsTotal"
                @size-change="handleSizeChange"
                @current-change="fetchRecords"
              />
            </div>
          </div>
        </template>
      </div>
    </div>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading, WarningFilled } from '@element-plus/icons-vue'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { API_BASE_URL } from '@/api/request'
import { getBookDetail } from '@/api/book'
import type { BookItem } from '@/api/book'
import { borrowBook, getBorrowRecords, returnBook } from '@/api/borrow'
import type { BorrowRecordItem } from '@/api/borrow'
import { isAdminUser } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const admin = isAdminUser()
const bookId = Number(route.params.id)

const book = ref<BookItem | null>(null)
const loading = ref(false)
const loadError = ref('')
const borrowing = ref(false)
const coverError = ref(false)

const records = ref<BorrowRecordItem[]>([])
const recordsTotal = ref(0)
const recordsLoading = ref(false)
const recordsError = ref('')
const pager = reactive({ pageNum: 1, pageSize: 5 })

const borrowedCount = computed(() => {
  if (!book.value) {
    return 0
  }
  return Math.max(0, (book.value.totalStock ?? 0) - (book.value.availableStock ?? 0))
})
const stockText = computed(() => {
  const available = book.value?.availableStock ?? 0
  if (available <= 0) {
    return '已借完'
  }
  if (available <= 2) {
    return '库存紧张'
  }
  return '可借阅'
})
const stockClass = computed(() => {
  const available = book.value?.availableStock ?? 0
  if (available <= 0) {
    return 'is-off'
  }
  if (available <= 2) {
    return 'is-warn'
  }
  return 'is-on'
})
const coverUrl = computed(() => {
  const cover = (book.value?.cover || '').trim()
  if (!cover) {
    return ''
  }
  if (/^(https?:)?\/\//i.test(cover) || cover.startsWith('data:')) {
    return cover
  }
  return `${API_BASE_URL}/${cover.replace(/^\/+/, '')}`
})

const fetchBook = async () => {
  if (!Number.isFinite(bookId) || bookId <= 0) {
    loadError.value = '图书id不合法'
    return
  }
  loading.value = true
  loadError.value = ''
  try {
    book.value = await getBookDetail(bookId)
    coverError.value = false
  } catch (error) {
    book.value = null
    loadError.value = (error as Error).message || '加载图书详情失败'
  } finally {
    loading.value = false
  }
}

const fetchRecords = async () => {
  if (!Number.isFinite(bookId) || bookId <= 0) {
    return
  }
  recordsLoading.value = true
  recordsError.value = ''
  try {
    const data = await getBorrowRecords({
      page: pager.pageNum,
      pageSize: pager.pageSize,
      bookId,
    })
    records.value = data.rows || []
    recordsTotal.value = Number(data.total) || 0
  } catch (error) {
    records.value = []
    recordsTotal.value = 0
    recordsError.value = (error as Error).message || '加载借阅记录失败'
  } finally {
    recordsLoading.value = false
  }
}

const reloadAll = () => {
  fetchBook()
  fetchRecords()
}

const handleSizeChange = (val: number) => {
  pager.pageSize = val
  pager.pageNum = 1
  fetchRecords()
}

const goBack = () => {
  router.push('/home/book')
}

const handleBorrow = () => {
  if (!book.value || borrowing.value) {
    return
  }
  if (book.value.availableStock <= 0) {
    ElMessage.warning('该图书暂无可借库存')
    return
  }
  ElMessageBox.confirm(
    `确认借阅《${book.value.title}》吗？借期 30 天，请按时归还。`,
    '借阅确认',
    {
      confirmButtonText: '借阅',
      cancelButtonText: '取消',
      type: 'info',
    }
  ).then(async () => {
    if (!book.value) {
      return
    }
    borrowing.value = true
    try {
      await borrowBook(book.value.id)
      ElMessage.success('借阅成功')
      pager.pageNum = 1
      reloadAll()
    } catch (error) {
      ElMessage.error((error as Error).message || '借阅失败，请稍后重试')
      fetchBook()
    } finally {
      borrowing.value = false
    }
  }).catch(() => {
    // 取消借阅
  })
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
      reloadAll()
    } catch (error) {
      ElMessage.error((error as Error).message || '归还失败，请稍后重试')
      fetchRecords()
    }
  }).catch(() => {
    // 取消归还
  })
}

onMounted(() => {
  reloadAll()
})
</script>

<style scoped>
.layout-detail{
    height: 100%;
    width: 100%;
    box-sizing: border-box;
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
    letter-spacing: 0.06em;
    color: #3a3a34;
    white-space: nowrap;
}
.page-en{
    font-family: Georgia, "Times New Roman", serif;
    font-style: italic;
    font-size: 12.5px;
    color: #9a9c92;
}
.head-actions{
    display: flex;
    align-items: center;
    gap: 8px;
}
.state-box{
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 10px;
    color: #7a7973;
    font-size: 13px;
}
.state-box.error{
    color: #a45e50;
}
.state-icon{
    font-size: 28px;
}
.state-actions{
    display: flex;
    gap: 8px;
}
.info-card{
    flex: 0 0 auto;
    display: flex;
    gap: 20px;
    padding: 18px;
    background: #faf8f0;
    border: 1px solid #ecede2;
    border-radius: 18px;
    box-shadow: 0 6px 18px rgba(98, 120, 88, 0.06);
}
.cover-box{
    width: 128px;
    height: 168px;
    flex: 0 0 128px;
    border-radius: 14px;
    overflow: hidden;
    background: #f1f4ec;
    border: 1px solid #e3e9dd;
}
.cover-img{
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
}
.cover-fallback{
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    padding: 12px 10px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    background:
      radial-gradient(90px 70px at 100% 0%, rgba(243, 233, 210, 0.9), rgba(243, 233, 210, 0) 70%),
      linear-gradient(160deg, #e7efe3 0%, #faf8f0 62%, #f3e9d2 100%);
    color: #5f7555;
}
.cover-mark{
    font-family: Georgia, "Times New Roman", serif;
    font-size: 10px;
    letter-spacing: 0.22em;
    color: #93a58c;
}
.cover-fallback b{
    font-family: "STKaiti", "KaiTi", serif;
    font-size: 42px;
    line-height: 1;
    color: #4f6447;
}
.cover-fallback em{
    font-style: normal;
    font-size: 10.5px;
    color: #9a9c92;
    letter-spacing: 0.04em;
}
.info-main{
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 12px;
}
.info-top{
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 14px;
}
.title-wrap h3{
    margin: 0 0 8px;
    font-family: "STKaiti", "KaiTi", "Microsoft YaHei", serif;
    font-size: 24px;
    line-height: 1.25;
    letter-spacing: 0.04em;
    color: #33382f;
}
.tag-row{
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
}
.sticker-tag{
    border-radius: 999px;
    font-weight: 600;
}
.sticker-tag.is-cat{
    background: #f3e9d2;
    border-color: #eadfc6;
    color: #7a6a48;
}
.sticker-tag.is-on{
    background: #e7efe3;
    border-color: #c9dac2;
    color: #4f6447;
}
.sticker-tag.is-warn{
    background: #f8f2e4;
    border-color: #eadfc6;
    color: #8a6d34;
}
.sticker-tag.is-off{
    background: #f7ece7;
    border-color: #e2cdc5;
    color: #a45e50;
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
.borrow-box{
    display: flex;
    align-items: center;
    gap: 14px;
    flex: 0 0 auto;
    padding: 8px 12px;
    background: #f4f7f1;
    border: 1px solid #e3ebde;
    border-radius: 14px;
}
.stock-num{
    display: flex;
    align-items: baseline;
    gap: 5px;
    font-size: 11.5px;
    color: #8e9086;
    white-space: nowrap;
}
.stock-num b{
    font-family: Georgia, "Times New Roman", serif;
    font-size: 24px;
    line-height: 1;
    color: #4f6447;
}
.stock-num b.empty{
    color: #b96a5c;
}
.stock-num em{
    font-style: normal;
    font-size: 11px;
    color: #9da096;
}
.borrow-btn{
    font-weight: 600;
}
.meta-grid{
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 8px 16px;
    padding: 12px 14px;
    background: #f7f9f4;
    border: 1px solid #eaeee3;
    border-radius: 12px;
}
.meta-item{
    display: flex;
    flex-direction: column;
    gap: 3px;
    min-width: 0;
}
.meta-item span{
    font-size: 11px;
    letter-spacing: 0.04em;
    color: #9a9c92;
}
.meta-item b{
    font-size: 13px;
    font-weight: 600;
    color: #4b5046;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.desc-box{
    display: flex;
    gap: 10px;
    font-size: 13px;
    line-height: 1.65;
}
.desc-box span{
    flex: 0 0 auto;
    font-size: 11px;
    letter-spacing: 0.04em;
    color: #9a9c92;
    padding-top: 2px;
}
.desc-box p{
    margin: 0;
    color: #5f6359;
    white-space: pre-wrap;
}
.record-panel{
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    gap: 10px;
}
.panel-head{
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 0 2px;
}
.panel-title{
    display: flex;
    align-items: baseline;
    gap: 8px;
}
.panel-title span{
    font-size: 15px;
    font-weight: 700;
    letter-spacing: 0.04em;
    color: #3a3a34;
}
.panel-title b{
    font-family: Georgia, "Times New Roman", serif;
    font-size: 16px;
    color: #627858;
}
.panel-tip{
    font-size: 12px;
    color: #9a9c92;
}
.table-wrap{
    flex: 1;
    min-height: 0;
    display: flex;
    position: relative;
}
.layout-detail :deep(.el-table){
    flex: 1;
    width: 100%;
    border: 1px solid #ecede2;
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 4px 14px rgba(98, 120, 88, 0.05);
}
.layout-detail :deep(.el-table .el-button){
    height: 30px;
    min-height: 30px;
    padding: 0 12px;
    font-size: 12px;
    font-weight: 500;
    border-radius: 10px;
    box-shadow: none;
}
.layout-detail :deep(.el-table__empty-block){
    min-height: 140px;
    background: #fcfbf6;
}
.normal-text{
    font-size: 12.5px;
    color: #a0a399;
}
.pager{
    flex: 0 0 32px;
    display: flex;
    align-items: center;
    justify-content: flex-end;
}
.load-error{
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
    margin: 14px auto;
    padding: 16px 24px;
    background: #fdf6f3;
    border: 1px solid #e8cfc7;
    border-radius: 12px;
}

@media (max-width: 1100px) {
    .meta-grid{
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
    .info-top{
        flex-direction: column;
    }
}
@media (max-width: 720px) {
    .info-card{
        flex-direction: column;
    }
    .cover-box{
        width: 100%;
        height: 120px;
        flex: 0 0 120px;
    }
    .page-en{
        display: none;
    }
}
</style>
