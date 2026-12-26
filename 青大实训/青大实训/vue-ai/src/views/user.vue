<template>
<el-config-provider :locale="zhCn">
<div class="layout-user">
    <div class="header">
        <div class="page-head">
            <div class="page-title">
                <span class="page-code">NCT-127 / 01</span>
                <span class="title-leaf" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M12 21c0-8 4-13 9-16-1 7-4 12-9 16z" fill="#AFC2A9" />
                        <path d="M12 21c0-6-3-10-8-12 1 6 3 10 8 12z" fill="#627858" opacity=".78" />
                        <path d="M13 20c1-4 3-8 6-11" stroke="#FAF8F0" stroke-width="1" stroke-linecap="round" />
                    </svg>
                </span>
                <h2>用户管理</h2>
                <span class="page-en">User Operations</span>
            </div>
            <div class="page-meta">
                <span>TOTAL</span>
                <b>{{ total }}</b>
                <span>RECORDS</span>
            </div>
        </div>

        <div class="action-bar">
            <div class="toolbar">
                <el-select v-model="query.searchField" style="width: 100px;">
                    <el-option label="用户名" value="username"></el-option>
                    <el-option label="昵称" value="realname"></el-option>
                </el-select>
                <el-input
                    v-model="query.keyword"
                    type="text"
                    style="width: 220px;"
                    :placeholder="query.searchField === 'username' ? '请输入用户名' : '请输入昵称'"
                    clearable
                    @keyup.enter="handleSearch"
                ></el-input>
                <el-select v-model="query.role" placeholder="全部角色" clearable style="width: 120px;">
                    <el-option
                        v-for="item in roleOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                    ></el-option>
                </el-select>
                <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px;">
                    <el-option label="启用" :value="1"></el-option>
                    <el-option label="禁用" :value="0"></el-option>
                </el-select>
                <el-button type="primary" :loading="loading" @click="handleSearch">搜索</el-button>
                <el-button @click="handleReset">重置</el-button>
            </div>
            <el-button type="success" class="btn-add" @click="openCreate"><span class="btn-mark">+</span>添加用户</el-button>
        </div>

        <div class="table-wrap">
        <el-table
            v-loading="loading"
            element-loading-text="数据加载中..."
            border
            :data="userdata"
            height="100%"
        >
            <el-table-column label="序号" prop="id" width="80"></el-table-column>
            <el-table-column label="昵称" prop="realname" min-width="140" class-name="col-realname"></el-table-column>
            <el-table-column label="用户名" prop="username" min-width="140" class-name="col-username"></el-table-column>
            <el-table-column label="密码" prop="password" min-width="220" class-name="col-password">
                <template #default="scope">
                    <PasswordCell :key="`${scope.row.id}-${scope.row.password ?? ''}`" :password="scope.row.password" />
                </template>
            </el-table-column>
            <el-table-column label="角色" prop="roleName" width="110">
                <template #default="scope">
                    <el-tag class="sticker-tag" :class="scope.row.role === 1 ? 'is-admin' : 'is-user'">
                        {{ roleNameMap[scope.row.role] || '用户' }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column label="状态" prop="status" width="100">
                <template #default="scope">
                    <el-tag class="sticker-tag" :class="scope.row.status === 1 ? 'is-on' : 'is-off'">
                        {{ scope.row.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
                <template #default="scope">
                    <el-button @click="deleteUserRow(scope.row)">删除</el-button>
                    <el-button type="warning" @click="openEdit(scope.row)">修改</el-button>
                </template>
            </el-table-column>
            <template #empty>
                <div v-if="!loading && loadError" class="load-error">
                    <el-text type="danger">{{ loadError }}</el-text>
                    <el-button type="primary" size="small" @click="fetchUsers">重新加载</el-button>
                </div>
                <el-empty v-else-if="!loading" :image-size="170" :description="hasFilter ? '未找到符合条件的用户' : '暂无用户数据'">
                    <template #image>
                        <div class="empty-illustration">
                            <svg viewBox="0 0 170 120" fill="none" xmlns="http://www.w3.org/2000/svg">
                                <ellipse cx="85" cy="103" rx="46" ry="7" fill="#E9EFE7" />
                                <circle cx="132" cy="28" r="13" fill="#F3E9D2" />
                                <circle cx="132" cy="28" r="8" fill="#F8F0DE" />
                                <path d="M24 44c9-5 18 3 28-1s16-2 22 3" stroke="#9DB199" stroke-width="1.5" stroke-linecap="round" opacity=".7" />
                                <path d="M106 52c8-4 15 1 22-2" stroke="#9DB199" stroke-width="1.4" stroke-linecap="round" opacity=".55" />
                                <path d="M64 92h42l-6 14H70l-6-14z" fill="#F3E9D2" stroke="#627858" stroke-width="1.8" stroke-linejoin="round" />
                                <path d="M62 92h46" stroke="#627858" stroke-width="1.8" stroke-linecap="round" />
                                <path d="M85 92V64" stroke="#627858" stroke-width="2" stroke-linecap="round" />
                                <path d="M85 78c-12 0-19-7-20-17 11 0 19 6 20 17z" fill="#AFC2A9" />
                                <path d="M85 71c10 0 17-6 18-15-10 0-17 6-18 15z" fill="#C9D8CE" />
                                <path d="M85 84c-7-1-11-5-13-10" stroke="#627858" stroke-width="1.2" stroke-linecap="round" opacity=".55" />
                                <path d="M34 74h12M30 81h9" stroke="#C3D0BD" stroke-width="1.4" stroke-linecap="round" stroke-dasharray="2 5" />
                                <path d="M124 88c4-2 8 1 12-1" stroke="#DCCFAE" stroke-width="1.5" stroke-linecap="round" />
                            </svg>
                        </div>
                    </template>
                    <el-button v-if="hasFilter" size="small" @click="handleReset">清空筛选条件</el-button>
                </el-empty>
            </template>
        </el-table>
        </div>

        <div class="pager">
            <el-pagination
                v-model:current-page="user.pageNum"
                v-model:page-size="user.pageSize"
                :page-sizes="[10, 20, 30, 40]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="total"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
        </div>

        <el-dialog
            v-model="dialogVisible"
            :title="isEdit ? '修改用户' : '添加用户'"
            width="480px"
            :close-on-click-modal="false"
            @closed="handleDialogClosed"
        >
            <el-form
                ref="formRef"
                v-loading="detailLoading"
                :model="form"
                :rules="rules"
                label-width="80px"
            >
                <el-form-item label="用户名" prop="username">
                    <el-input
                        v-model="form.username"
                        type="text"
                        placeholder="请输入3-20位用户名"
                        maxlength="20"
                        clearable
                    ></el-input>
                </el-form-item>
                <el-form-item label="昵称" prop="realname">
                    <el-input
                        v-model="form.realname"
                        type="text"
                        placeholder="请输入昵称"
                        maxlength="20"
                        clearable
                    ></el-input>
                </el-form-item>
                <el-form-item label="密码" prop="password">
                    <el-input
                        v-model="form.password"
                        type="password"
                        show-password
                        :placeholder="isEdit ? '留空则不修改密码' : '请输入6-20位密码'"
                        maxlength="20"
                        clearable
                    ></el-input>
                </el-form-item>
                <el-form-item label="角色" prop="role">
                    <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%;">
                        <el-option
                            v-for="item in roleOptions"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value"
                        ></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-switch
                        v-model="form.status"
                        :active-value="1"
                        :inactive-value="0"
                        active-text="启用"
                        inactive-text="禁用"
                    ></el-switch>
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
<script setup lang="ts" >
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import {
    checkUsername,
    createUser,
    deleteUser,
    getUserDetail,
    getUsers,
    updateUser,
} from '@/api/user'
import type { UserItem, UserPayload, UserQuery } from '@/api/user'
import PasswordCell from '@/components/PasswordCell.vue'

const roleOptions = [
    { label: '管理员', value: 1 },
    { label: '用户', value: 3 },
]
const roleNameMap: Record<number, string> = { 1: '管理员', 3: '用户' }

// 列表数据
let userdata = ref<UserItem[]>([])
const total = ref(0)
const loading = ref(false)
const loadError = ref('')

// 分页与查询条件
let user = ref({
    pageNum: 1,
    pageSize: 10,
})
const query = reactive<{
    searchField: 'username' | 'realname'
    keyword: string
    role: number | '' | undefined
    status: number | '' | undefined
}>({
    searchField: 'username',
    keyword: '',
    role: undefined,
    status: undefined,
})
const hasFilter = computed(() =>
    Boolean(query.keyword.trim()) ||
    typeof query.role === 'number' ||
    typeof query.status === 'number'
)

// 新增 / 编辑弹窗
const dialogVisible = ref(false)
const detailLoading = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const isEdit = computed(() => editingId.value !== null)
const formRef = ref<FormInstance>()
const form = reactive<{
    username: string
    realname: string
    password: string
    role: number | undefined
    status: number
}>({
    username: '',
    realname: '',
    password: '',
    role: 3,
    status: 1,
})

const validateUsername = async (_rule: unknown, value: string, callback: (error?: Error) => void) => {
    const username = (value || '').trim()
    if (!username) {
        callback(new Error('请输入用户名'))
        return
    }
    if (username.length < 3 || username.length > 20) {
        callback(new Error('用户名长度需为3-20位'))
        return
    }
    // 编辑时允许保留原用户名，重名校验由后端提交时统一处理
    if (isEdit.value) {
        callback()
        return
    }
    try {
        const exists = await checkUsername(username)
        if (exists) {
            callback(new Error('该用户名已存在'))
        } else {
            callback()
        }
    } catch (error) {
        callback(new Error((error as Error).message || '用户名校验失败'))
    }
}

const validateRealname = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
    const realname = (value || '').trim()
    if (!realname) {
        callback(new Error('请输入昵称'))
    } else if (realname.length > 20) {
        callback(new Error('昵称长度不能超过20位'))
    } else {
        callback()
    }
}

const validatePassword = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
    const password = value || ''
    if (!password) {
        // 新增必填，编辑留空表示不修改密码
        callback(isEdit.value ? undefined : new Error('请输入密码'))
        return
    }
    if (password.length < 6 || password.length > 20) {
        callback(new Error('密码长度需为6-20位'))
        return
    }
    if (!password.trim()) {
        callback(new Error('密码不能全为空格'))
        return
    }
    callback()
}

const rules = computed<FormRules>(() => ({
    username: [{ required: true, validator: validateUsername, trigger: 'blur' }],
    realname: [{ required: true, validator: validateRealname, trigger: 'blur' }],
    password: [{ required: !isEdit.value, validator: validatePassword, trigger: ['blur', 'change'] }],
    role: [{ required: true, message: '请选择角色', trigger: 'change' }],
}))

// 拼接查询参数，空值不传给后端
const buildQuery = (): UserQuery => {
    const params: UserQuery = {
        page: user.value.pageNum,
        pageSize: user.value.pageSize,
    }
    const keyword = query.keyword.trim()
    if (keyword) {
        if (query.searchField === 'username') {
            params.username = keyword
        } else {
            params.realname = keyword
        }
    }
    if (typeof query.role === 'number') {
        params.role = query.role
    }
    if (typeof query.status === 'number') {
        params.status = query.status
    }
    return params
}

// 加载用户列表
const fetchUsers = async () => {
    loading.value = true
    loadError.value = ''
    try {
        const data = await getUsers(buildQuery())
        userdata.value = data.rows || []
        total.value = Number(data.total) || 0
        // 删除后当前页已无数据时自动回退到最后一页
        if (userdata.value.length === 0 && total.value > 0 && user.value.pageNum > 1) {
            user.value.pageNum = Math.max(1, Math.ceil(total.value / user.value.pageSize))
            await fetchUsers()
            return
        }
    } catch (error) {
        userdata.value = []
        total.value = 0
        loadError.value = (error as Error).message || '加载用户列表失败'
    } finally {
        loading.value = false
    }
}

const handleSearch = () => {
    user.value.pageNum = 1
    fetchUsers()
}

const handleReset = () => {
    query.searchField = 'username'
    query.keyword = ''
    query.role = undefined
    query.status = undefined
    user.value.pageNum = 1
    fetchUsers()
}

const handleSizeChange = (val: number) => {
    user.value.pageSize = val
    user.value.pageNum = 1
    fetchUsers()
}

const handleCurrentChange = () => {
    fetchUsers()
}

const resetFormData = () => {
    form.username = ''
    form.realname = ''
    form.password = ''
    form.role = 3
    form.status = 1
}

// 打开新增弹窗
const openCreate = () => {
    editingId.value = null
    resetFormData()
    dialogVisible.value = true
    nextTick(() => formRef.value?.clearValidate())
}

// 打开编辑弹窗，并从后端拉取最新详情
const openEdit = async (row: UserItem) => {
    editingId.value = row.id
    resetFormData()
    form.username = row.username || ''
    form.realname = row.realname || ''
    form.role = row.role
    form.status = row.status ?? 1
    dialogVisible.value = true
    nextTick(() => formRef.value?.clearValidate())
    detailLoading.value = true
    try {
        const detail = await getUserDetail(row.id)
        // 弹窗已关闭或已切换到其它用户时，丢弃过期的详情结果
        if (editingId.value !== row.id) {
            return
        }
        form.username = detail.username || ''
        form.realname = detail.realname || ''
        form.role = detail.role
        form.status = detail.status ?? 1
    } catch (error) {
        ElMessage.error((error as Error).message || '获取用户详情失败')
    } finally {
        detailLoading.value = false
    }
}

const handleDialogClosed = () => {
    editingId.value = null
    resetFormData()
    formRef.value?.clearValidate()
}

// 提交新增 / 编辑表单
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
        const payload: UserPayload = {
            username: form.username.trim(),
            realname: form.realname.trim(),
            role: form.role as number,
            status: form.status,
        }
        const password = form.password.trim()
        if (isEdit.value) {
            payload.id = editingId.value as number
            if (password) {
                payload.password = form.password
            }
            await updateUser(payload)
            ElMessage.success('修改成功')
        } else {
            payload.password = form.password
            await createUser(payload)
            ElMessage.success('添加成功')
            // 新增成功后回到第一页，便于看到最新数据
            user.value.pageNum = 1
        }
        dialogVisible.value = false
        fetchUsers()
    } catch (error) {
        ElMessage.error((error as Error).message || '操作失败，请稍后重试')
    } finally {
        submitting.value = false
    }
}

// 删除用户（二次确认）
const deleteUserRow = (row: UserItem) => {
    ElMessageBox.confirm(
        `确认删除用户「${row.username}」吗？删除后不可恢复。`,
        '删除确认',
        {
            confirmButtonText: '删除',
            cancelButtonText: '取消',
            type: 'warning',
        }
    ).then(async () => {
        try {
            await deleteUser(row.id)
            ElMessage.success('删除成功')
            // 当前页仅剩一条且不是第一页时，页码回退一页
            if (userdata.value.length === 1 && user.value.pageNum > 1) {
                user.value.pageNum -= 1
            }
            fetchUsers()
        } catch (error) {
            ElMessage.error((error as Error).message || '删除失败，请稍后重试')
        }
    }).catch(() => {
        // 取消删除
    })
}

onMounted(() => {
    fetchUsers()
})
</script>
<style scoped>
.layout-user{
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

/* ---------- 筛选操作栏 ---------- */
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
.action-bar::before{
    display: none;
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
.layout-user :deep(.el-table){
    flex: 1;
    width: 100%;
    border: 1px solid #ecede2;
    border-radius: 18px;
    overflow: hidden;
    box-shadow: 0 6px 18px rgba(98, 120, 88, 0.06);
}
.layout-user :deep(.el-table__inner-wrapper){
    border-radius: 17px;
}
.layout-user :deep(.el-table th.el-table__cell:first-child .cell),
.layout-user :deep(.el-table td.el-table__cell:first-child .cell){
    padding-left: 20px;
}
.layout-user :deep(.el-table th.el-table__cell:last-child .cell),
.layout-user :deep(.el-table td.el-table__cell:last-child .cell){
    padding-right: 18px;
}
.layout-user :deep(.el-table td.el-table__cell.col-username .cell){
    color: #3a3a34;
    font-weight: 600;
    letter-spacing: 0.01em;
}
.layout-user :deep(.el-table td.el-table__cell.col-realname .cell){
    color: #74756d;
}
.layout-user :deep(.el-table .el-button){
    height: 30px;
    min-height: 30px;
    padding: 0 12px;
    font-size: 12px;
    font-weight: 500;
    border-radius: 10px;
    box-shadow: none;
}
.layout-user :deep(.el-table .el-button:hover),
.layout-user :deep(.el-table .el-button:focus){
    transform: none;
    box-shadow: 0 2px 6px rgba(98, 120, 88, 0.1);
}
.layout-user :deep(.el-table .el-button + .el-button){
    margin-left: 8px;
}
.layout-user :deep(.el-table .el-button:not(.el-button--warning):hover){
    background: #f7ece7;
    color: #a45e50;
    border-color: #e2bdb2;
}
.layout-user :deep(.el-table__empty-block){
    min-height: 230px;
    background: #fcfbf6;
}

/* 空状态手绘小插画 */
.empty-illustration{
    width: 170px;
    height: 120px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    justify-content: center;
}
.empty-illustration svg{
    display: block;
    width: 100%;
    height: 100%;
    transform-origin: 50% 85%;
    animation: plantSway 5.5s ease-in-out infinite;
}
@keyframes plantSway{
    0%, 100% { transform: rotate(-1.2deg); }
    50% { transform: rotate(1.2deg); }
}

/* ---------- 分页 ---------- */
.pager{
    flex: 0 0 34px;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding-top: 2px;
}

/* ---------- 错误状态 ---------- */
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
    box-shadow: 0 4px 12px rgba(185, 106, 92, 0.08);
}
.load-error :deep(.el-text){
    font-size: 13px;
    letter-spacing: 0.01em;
}

@media (prefers-reduced-motion: reduce) {
    .empty-illustration svg{
        animation: none;
    }
}
</style>
