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

const canBook = (row) => row.status === 1 && row.availableCount > 0

const handleBook = (row) => {
  // status=1 且 availableCount>0 才能预订
  if (!canBook(row)) {
    ElMessage.warning('该房型暂无可用房间')
    return
  }
  ElMessageBox.prompt('请输入入住天数', '预订房间', {
    confirmButtonText: '确认预订',
    cancelButtonText: '取消',
    inputPattern: /^[1-9]\d*$/,
    inputErrorMessage: '请输入正整数天数'
  }).then(async ({ value }) => {
    const days = parseInt(value)
    const checkInDate = new Date().toISOString().split('T')[0]
    const checkOutDate = new Date(Date.now() + days * 86400000).toISOString().split('T')[0]
    await createBookingService({
      roomId: row.id,
      hotelId: Number(hotelId),
      hotelName: hotel.value.name,
      checkInDate,
      checkOutDate,
      guestCount: 1,
      contactName: '',
      contactPhone: ''
    })
    ElMessage.success('预订成功')
    loadData()
  }).catch(() => {})
}

// status=1 且 availableCount>0 → 可预订（绿色）
// status=1 但 availableCount=0 → 已售罄（橙色）
// status=0 → 已下架（灰色）
const statusText = (row) => {
  if (row.status === 0) return '已下架'
  return row.availableCount > 0 ? '可预订' : '已售罄'
}
const statusType = (row) => {
  if (row.status === 0) return 'info'
  return row.availableCount > 0 ? 'success' : 'warning'
}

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
      <el-table-column prop="roomType" label="房型" width="150" />
      <el-table-column prop="roomName" label="房间名称" />
      <el-table-column prop="price" label="价格(元/晚)" width="140" />
      <el-table-column label="剩余房间" width="100">
        <template #default="{ row }">
          {{ row.availableCount }} / {{ row.totalCount }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row)">{{ statusText(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            :disabled="!canBook(row)"
            @click="handleBook(row)"
          >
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