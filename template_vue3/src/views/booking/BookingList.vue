<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoomsByHotelIdService, getHotelListService } from '@/api/hotel'
import { getMyBookingService, createBookingService, cancelBookingService } from '@/api/booking'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

// ===== 酒店搜索相关 =====
const searchKeyword = ref('')
const searchedHotels = ref([])
const searchLoading = ref(false)
const selectedHotel = ref(null)  // 当前选中的酒店 { id, name }

// ===== 房间预订区 =====
const roomList = ref([])
const dialogVisible = ref(false)
const currentRoom = ref({})
const bookingForm = reactive({
  checkInDate: '',
  checkOutDate: '',
  guestCount: 1,
  contactName: '',
  contactPhone: ''
})

// 根据酒店ID加载房间列表
const loadRoomsByHotel = async (hotelId) => {
  try {
    const res = await getRoomsByHotelIdService(hotelId)
    roomList.value = res.data || []
  } catch (e) {
    console.error(e)
    ElMessage.error('加载房间列表失败')
  }
}

// 打开预订弹窗
const openBookingDialog = (room) => {
  currentRoom.value = room
  bookingForm.checkInDate = ''
  bookingForm.checkOutDate = ''
  bookingForm.guestCount = 1
  bookingForm.contactName = ''
  bookingForm.contactPhone = ''
  dialogVisible.value = true
}

// 提交预订
const submitBooking = async () => {
  if (!bookingForm.checkInDate || !bookingForm.checkOutDate) {
    ElMessage.warning('请选择入住和离店日期')
    return
  }
  if (!bookingForm.contactName || !bookingForm.contactPhone) {
    ElMessage.warning('请填写联系人信息')
    return
  }
  try {
    await createBookingService({
      roomId: currentRoom.value.id,
      hotelName: selectedHotel.value.name,
      checkInDate: bookingForm.checkInDate,
      checkOutDate: bookingForm.checkOutDate,
      guestCount: bookingForm.guestCount,
      contactName: bookingForm.contactName,
      contactPhone: bookingForm.contactPhone
    })
    ElMessage.success('预订成功')
    dialogVisible.value = false
    loadMyBookings()
  } catch (e) {
    console.error(e)
    ElMessage.error('预订失败')
  }
}

// ===== 酒店搜索方法 =====
const searchHotels = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入酒店名称或关键词')
    return
  }
  searchLoading.value = true
  try {
    const res = await getHotelListService({ keyword: searchKeyword.value, pageSize: 20 })
    searchedHotels.value = res.data?.records || res.data || []
  } catch (e) {
    console.error(e)
    ElMessage.error('搜索酒店失败')
  } finally {
    searchLoading.value = false
  }
}

// 选择酒店
const selectHotel = (hotel) => {
  selectedHotel.value = { id: hotel.id, name: hotel.name }
  loadRoomsByHotel(hotel.id)
  searchedHotels.value = [] // 清空搜索结果
}

// 返回搜索（清除选中酒店，重新搜索）
const backToSearch = () => {
  selectedHotel.value = null
  roomList.value = []
  searchKeyword.value = ''
}

// ===== 我的预订列表 =====
const myBookings = ref([])
const bookingLoading = ref(false)

const loadMyBookings = async () => {
  bookingLoading.value = true
  try {
    const res = await getMyBookingService()
    myBookings.value = res.data || []
  } catch (e) {
    console.error(e)
    ElMessage.error('加载预订列表失败')
  } finally {
    bookingLoading.value = false
  }
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定取消该预订吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelBookingService(row.id)
      ElMessage.success('已取消')
      loadMyBookings()
    } catch (e) {
      ElMessage.error('取消失败')
    }
  }).catch(() => {})
}

// 工具函数
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

const statusMap = {
  1: { text: '待支付', type: 'warning' },
  2: { text: '已确认', type: 'success' },
  3: { text: '已取消', type: 'info' },
  4: { text: '已完成', type: '' }
}

// 初始化：如果路由参数带了酒店ID，直接加载房间
onMounted(async () => {
  const hotelId = route.query.hotelId
  const hotelName = route.query.hotelName
  if (hotelId && hotelName) {
    selectedHotel.value = { id: Number(hotelId), name: hotelName }
    await loadRoomsByHotel(hotelId)
  }
  loadMyBookings()
})

// 当路由参数变化时（例如从酒店列表跳转），更新选中酒店
watch(() => route.query.hotelId, (newId) => {
  if (newId) {
    selectedHotel.value = { id: Number(newId), name: route.query.hotelName || '' }
    loadRoomsByHotel(newId)
  }
})
</script>

<template>
  <div class="booking-container">
    <!-- 酒店搜索区（没有选中酒店时显示） -->
    <div v-if="!selectedHotel" class="section search-section">
      <h2>预订酒店</h2>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="输入酒店名称或关键词搜索"
          size="large"
          clearable
          @keyup.enter="searchHotels"
        >
          <template #append>
            <el-button :loading="searchLoading" icon="Search" @click="searchHotels">
              搜索
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 搜索结果 -->
      <div v-if="searchedHotels.length > 0" class="search-results">
        <el-card v-for="hotel in searchedHotels" :key="hotel.id" class="hotel-item" shadow="hover">
          <div class="hotel-info" @click="selectHotel(hotel)">
            <div class="hotel-name">{{ hotel.name }}</div>
            <div class="hotel-address">
              {{ hotel.address }} |
              <el-rate v-model="hotel.score" disabled show-score text-color="#ff9900" score-template="{value}分" />
            </div>
            <div class="hotel-tags">
              <el-tag type="warning">{{ hotel.starLevel }}星</el-tag>
              <el-tag>{{ hotel.businessArea }}</el-tag>
            </div>
          </div>
        </el-card>
      </div>
      <div v-else-if="searchKeyword && !searchLoading" class="empty-tip">
        未找到相关酒店，请尝试其他关键词
      </div>
    </div>

    <!-- 已选中酒店：房间列表和预订记录 -->
    <template v-else>
      <div class="section">
        <div class="hotel-header">
          <el-button type="text" @click="backToSearch">
            <el-icon><ArrowLeft /></el-icon> 重新搜索酒店
          </el-button>
          <h2 style="margin-top: 12px;">{{ selectedHotel.name }} - 可用房间</h2>
        </div>
        <el-row :gutter="16">
          <el-col v-for="room in roomList" :key="room.id" :span="8">
            <el-card class="room-card" shadow="hover">
              <div class="room-name">{{ room.roomName }}</div>
              <div class="room-type">{{ room.roomType }}</div>
              <div class="room-price">
                ¥{{ room.price }}
                <span style="text-decoration: line-through; color: #999; font-size: 12px;">
                  ¥{{ room.originalPrice }}
                </span>
              </div>
              <div class="room-count">剩余 {{ room.availableCount }} 间</div>
              <el-button
                type="primary"
                size="small"
                style="margin-top: 10px; width: 100%;"
                @click="openBookingDialog(room)"
              >
                预订
              </el-button>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 预订弹窗 -->
      <el-dialog v-model="dialogVisible" title="预订房间" width="420px">
        <el-form :model="bookingForm" label-width="80px">
          <el-form-item label="入住日期">
            <el-date-picker
              v-model="bookingForm.checkInDate"
              type="date"
              placeholder="选择入住日期"
              style="width: 100%;"
            />
          </el-form-item>
          <el-form-item label="离店日期">
            <el-date-picker
              v-model="bookingForm.checkOutDate"
              type="date"
              placeholder="选择离店日期"
              style="width: 100%;"
            />
          </el-form-item>
          <el-form-item label="入住人数">
            <el-input-number v-model="bookingForm.guestCount" :min="1" :max="4" />
          </el-form-item>
          <el-form-item label="联系人">
            <el-input v-model="bookingForm.contactName" placeholder="姓名" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="bookingForm.contactPhone" placeholder="手机号" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitBooking">确认预订</el-button>
        </template>
      </el-dialog>
    </template>

    <!-- 我的预订记录（始终显示） -->
    <div class="section">
      <h2>我的预订记录</h2>
      <el-table
        v-loading="bookingLoading"
        :data="myBookings"
        border
        stripe
        empty-text="暂无预订记录"
      >
        <el-table-column prop="orderNo" label="订单编号" width="180" />
        <el-table-column prop="hotelName" label="酒店名称" min-width="150" />
        <el-table-column prop="roomName" label="房型" min-width="120" />
        <el-table-column label="入住日期" width="120">
          <template #default="{ row }">{{ formatDate(row.checkInDate) }}</template>
        </el-table-column>
        <el-table-column label="离店日期" width="120">
          <template #default="{ row }">{{ formatDate(row.checkOutDate) }}</template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="70" />
        <el-table-column label="总价" width="100">
          <template #default="{ row }">¥{{ row.payAmount || row.totalPrice }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.orderStatus]?.type || 'info'">
              {{ statusMap[row.orderStatus]?.text || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.orderStatus === 1 || row.orderStatus === 2"
              type="danger"
              size="small"
              link
              @click="handleCancel(row)"
            >
              取消
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.booking-container {
  .section {
    margin-bottom: 30px;
    h2 {
      font-size: 18px;
      font-weight: 600;
      margin-bottom: 16px;
      color: #1e2a3a;
    }
  }
  .search-section {
    .search-bar {
      max-width: 500px;
      margin-bottom: 20px;
    }
    .search-results {
      .hotel-item {
        margin-bottom: 10px;
        cursor: pointer;
        transition: transform 0.2s;
        &:hover {
          transform: translateY(-2px);
        }
        .hotel-info {
          .hotel-name {
            font-size: 16px;
            font-weight: 600;
            margin-bottom: 8px;
          }
          .hotel-address {
            font-size: 13px;
            color: #666;
            display: flex;
            align-items: center;
            gap: 8px;
          }
          .hotel-tags {
            margin-top: 8px;
            display: flex;
            gap: 6px;
          }
        }
      }
    }
    .empty-tip {
      color: #999;
      text-align: center;
      margin-top: 20px;
    }
  }
  .hotel-header {
    margin-bottom: 16px;
  }
  .room-card {
    border-radius: 12px;
    margin-bottom: 12px;
    .room-name { font-size: 16px; font-weight: 600; }
    .room-type { color: #666; font-size: 13px; margin-top: 4px; }
    .room-price { font-size: 20px; color: #e74c3c; font-weight: 700; margin-top: 8px; }
    .room-count { font-size: 12px; color: #999; margin-top: 4px; }
  }
}
</style>