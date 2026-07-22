<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHotelListService, deleteHotelService } from '@/api/hotel'

const router = useRouter()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const keyword = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getHotelListService({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value
    })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleReset = () => {
  keyword.value = ''
  pageNum.value = 1
  loadData()
}

const handleViewRooms = (row) => {
  router.push(`/hotel/${row.id}/rooms`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该酒店吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteHotelService(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

const handlePageChange = (val) => {
  pageNum.value = val
  loadData()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <el-card class="page-container">
    <template #header>
      <div class="header">
        <span>酒店列表</span>
      </div>
    </template>

    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="请输入酒店名称/地址关键词"
        clearable
        class="search-input"
        @keyup.enter="handleSearch"
        @clear="handleReset"
      />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="酒店名称" />
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column prop="star" label="星级" width="80">
        <template #default="{ row }">
          {{ row.star }}星
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleViewRooms(row)">查看房间</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pagination"
      background
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      :current-page="pageNum"
      :page-size="pageSize"
      :page-sizes="[5, 10, 20, 50]"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />
  </el-card>
</template>

<style scoped lang="scss">
.page-container {
  margin: 20px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-input {
  width: 320px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
  display: flex;
}
</style>