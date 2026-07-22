<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getRoomsByHotelIdService, getHotelByIdService } from '@/api/hotel'
import { createBookingService } from '@/api/booking'

const route = useRoute()
const hotelId = route.params.id

const hotel = ref({})
const roomList = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const submitLoading = ref(false)
const currentRoom = ref({})

const bookingForm = reactive({
  checkInDate: '',
  checkOutDate: '',
  guestCount: 1,
  contactName: '',
  contactPhone: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const hotelRes = await getHotelByIdService(hotelId)
    hotel.value = hotelRes.data || {}

    const roomRes = await getRoomsByHotelIdService(hotelId)
    roomList.value = roomRes.data || []
  } finally {
    loading.value = false
  }
}

const canBook = (row) => row.status === 1 && row.availableCount > 0

const statusText = (row) => {
  if (row.status === 0) return '已下架'
  return row.availableCount > 0 ? '可预订' : '已售罄'
}

const statusType = (row) => {
  if (row.status === 0) return 'info'
  return row.availableCount > 0 ? 'success' : 'warning'
}

const resetBookingForm = () => {
  bookingForm.checkInDate = ''
  bookingForm.checkOutDate = ''
  bookingForm.guestCount = 1
  bookingForm.contactName = ''
  bookingForm.contactPhone = ''
}

const openBookingDialog = (row) => {
  if (!canBook(row)) {
    ElMessage.warning('该房型暂无可用房间')
    return
  }
  currentRoom.value = row
  resetBookingForm()
  dialogVisible.value = true
}

const closeDialog = () => {
  dialogVisible.value = false
  resetBookingForm()
}

const totalDays = computed(() => {
  if (!bookingForm.checkInDate || !bookingForm.checkOutDate) return 0
  const start = new Date(bookingForm.checkInDate).getTime()
  const end = new Date(bookingForm.checkOutDate).getTime()
  const diff = Math.floor((end - start) / 86400000)
  return diff > 0 ? diff : 0
})

const totalPrice = computed(() => {
  const price = Number(currentRoom.value.price || 0)
  return totalDays.value * price
})

const submitBooking = async () => {
  if (!bookingForm.checkInDate || !bookingForm.checkOutDate) {
    ElMessage.warning('请选择入住日期和离店日期')
    return
  }

  if (new Date(bookingForm.checkOutDate) <= new Date(bookingForm.checkInDate)) {
    ElMessage.warning('离店日期必须晚于入住日期')
    return
  }

  if (!bookingForm.contactName.trim()) {
    ElMessage.warning('请输入联系人')
    return
  }

  if (!bookingForm.contactPhone.trim()) {
    ElMessage.warning('请输入联系电话')
    return
  }

  submitLoading.value = true
  try {
    await createBookingService({
      roomId: currentRoom.value.id,
      hotelId: Number(hotelId),
      hotelName: hotel.value.name,
      checkInDate: bookingForm.checkInDate,
      checkOutDate: bookingForm.checkOutDate,
      guestCount: bookingForm.guestCount,
      contactName: bookingForm.contactName,
      contactPhone: bookingForm.contactPhone
    })
    ElMessage.success('预订成功')
    dialogVisible.value = false
    resetBookingForm()
    loadData()
  } finally {
    submitLoading.value = false
  }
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
      <el-table-column prop="roomName" label="房间名称" min-width="160" />
      <el-table-column prop="price" label="价格(元/晚)" width="140" />
      <el-table-column label="剩余房间" width="110">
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
            @click="openBookingDialog(row)"
          >
            预订
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      title="预订房间"
      width="460px"
      destroy-on-close
    >
      <div class="dialog-room-info">
        <div><span class="label">酒店：</span>{{ hotel.name }}</div>
        <div><span class="label">房型：</span>{{ currentRoom.roomName }} / {{ currentRoom.roomType }}</div>
        <div><span class="label">价格：</span><span class="price">¥{{ currentRoom.price }}</span> / 晚</div>
      </div>

      <el-form label-width="90px" class="booking-form">
        <el-form-item label="入住日期">
          <el-date-picker
            v-model="bookingForm.checkInDate"
            type="date"
            placeholder="选择入住日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="离店日期">
          <el-date-picker
            v-model="bookingForm.checkOutDate"
            type="date"
            placeholder="选择离店日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="入住人数">
          <el-input-number
            v-model="bookingForm.guestCount"
            :min="1"
            :max="4"
          />
        </el-form-item>

        <el-form-item label="联系人">
          <el-input
            v-model="bookingForm.contactName"
            placeholder="请输入联系人姓名"
          />
        </el-form-item>

        <el-form-item label="联系电话">
          <el-input
            v-model="bookingForm.contactPhone"
            placeholder="请输入联系电话"
          />
        </el-form-item>
      </el-form>

      <div class="booking-summary">
        <div>入住天数：{{ totalDays }} 天</div>
        <div>预估总价：<span class="total-price">¥{{ totalPrice }}</span></div>
      </div>

      <template #footer>
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitBooking">
          确认预订
        </el-button>
      </template>
    </el-dialog>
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

.dialog-room-info {
  margin-bottom: 18px;
  padding: 12px 14px;
  background: #f8fafc;
  border-radius: 8px;
  line-height: 1.9;
  color: #334155;

  .label {
    color: #64748b;
  }

  .price {
    color: #e74c3c;
    font-weight: 700;
  }
}

.booking-form {
  margin-top: 8px;
}

.booking-summary {
  margin-top: 8px;
  padding: 12px 14px;
  background: #fff7ed;
  border: 1px solid #fed7aa;
  border-radius: 8px;
  color: #9a3412;
  line-height: 1.8;

  .total-price {
    font-size: 18px;
    font-weight: 700;
    color: #ea580c;
  }
}
</style>