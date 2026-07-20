<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyBookingService, cancelBookingService } from '@/api/booking'

const tableData = ref([])
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyBookingService(1)
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

const handleCancel = (row) => {
  if (row.status !== 0) {
    ElMessage.warning('该订单不可取消')
    return
  }
  ElMessageBox.confirm('确定取消预订吗？', '提示', { type: 'warning' })
    .then(async () => {
      await cancelBookingService(row.id)
      ElMessage.success('取消成功')
      loadData()
    })
    .catch(() => {})
}

const statusText = (status) => {
  const map = { 0: '待入住', 1: '已完成', 2: '已取消' }
  return map[status] || '未知'
}
const statusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[status] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <el-card class="page-container">
    <template #header>
      <div class="header">
        <span>我的预订</span>
      </div>
    </template>
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="订单ID" width="100" />
      <el-table-column prop="hotelId" label="酒店ID" width="100" />
      <el-table-column prop="roomId" label="房间ID" width="100" />
      <el-table-column prop="checkInDate" label="入住日期" width="150" />
      <el-table-column prop="totalPrice" label="总价" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="danger" link :disabled="row.status !== 0" @click="handleCancel(row)">
            取消预订
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped lang="scss">
.page-container {
  margin: 20px;
}
</style>
