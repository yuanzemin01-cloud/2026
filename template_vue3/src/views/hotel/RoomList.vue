<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoomsByHotelIdService, getHotelByIdService } from '@/api/hotel'
import { createBookingService } from '@/api/booking'

const route = useRoute()
const hotelId = route.params.id
const hotel = ref({})
const roomList = ref([])
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const hotelRes = await getHotelByIdService(hotelId)
    hotel.value = hotelRes.data
    const roomRes = await getRoomsByHotelIdService(hotelId)
    roomList.value = roomRes.data
  } finally {
    loading.value = false
  }
}

const handleBook = (row) => {
  if (row.status === 1) {
    ElMessage.warning('该房间已被预订')
    return
  }
  ElMessageBox.prompt('请输入入住天数', '预订房间', {
    confirmButtonText: '确认预订',
    cancelButtonText: '取消',
    inputPattern: /^\d+$/,
    inputErrorMessage: '请输入数字'
  }).then(async ({ value }) => {
    const days = parseInt(value)
    const totalPrice = (row.price * days).toFixed(2)
    await createBookingService({
      userId: 1,
      roomId: row.id,
      hotelId: hotelId,
      checkInDate: new Date().toISOString().split('T')[0],
      totalPrice: totalPrice
    })
    ElMessage.success('预订成功')
    loadData()
  }).catch(() => {})
}

const statusText = (status) => status === 0 ? '空闲' : '已预订'
const statusType = (status) => status === 0 ? 'success' : 'info'

onMounted(() => {
  loadData()
})
</script>

<template>
  <el-card class="page-container">
    <template #header>
      <div class="header">
        <span>{{ hotel.name }} — 房间列表</span>
      </div>
    </template>
    <el-table :data="roomList" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="roomNo" label="房间号" width="120" />
      <el-table-column prop="type" label="房型" width="150" />
      <el-table-column prop="price" label="价格(元/晚)" width="150" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link :disabled="row.status === 1" @click="handleBook(row)">
            预订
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
