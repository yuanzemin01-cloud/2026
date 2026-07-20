<script setup>
import {
  CaretBottom,
  Crop,
  EditPen,
  Goods,
  Management,
  Promotion,
  SwitchButton,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import avatar from '@/assets/default.png'
import { userInfoService } from "@/api/user"
import { useUserInfoStore } from "@/stores/userInfo"
import { useRouter } from "vue-router"
import { ElMessage, ElMessageBox } from "element-plus"

const userInfoStore = useUserInfoStore()
const getUserInfo = () => {
  userInfoService().then(res => {
    if (res.data.username === '模拟用户') {
      router.push('/login')
    } else {
      userInfoStore.setUserInfo(res.data)
    }
  })
}
getUserInfo()

const router = useRouter()
const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm(
      '你确认要退出吗？',
      '温馨提示',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(async () => {
      userInfoStore.removeUserInfo()
      ElMessage.success("退出成功")
      await router.push('/login')
    })
  } else {
    router.push('/user/' + command)
  }
}
</script>

<template>
  <div class="app-shell">
    <!-- 全局背景光晕（与登录页呼应） -->
    <div class="bg-orb orb-1"></div>
    <div class="bg-orb orb-2"></div>
    <div class="bg-orb orb-3"></div>

    <el-container class="layout-container">
      <!-- 左侧菜单：玻璃卡片 -->
      <el-aside width="220px" class="glass-aside">
        <div class="aside-logo"></div>
        <div class="menu-wrapper">
          <el-menu
            active-text-color="#5b7fff"
            background-color="transparent"
            text-color="#4a5568"
            router
            class="modern-menu"
          >
            <el-menu-item index="/user/list">
              <el-icon><Promotion /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/hotel/list">
              <el-icon><Management /></el-icon>
              <span>酒店管理</span>
            </el-menu-item>
            <el-menu-item index="/booking/list">
              <el-icon><Goods /></el-icon>
              <span>我的预订</span>
            </el-menu-item>
            <el-sub-menu>
              <template #title>
                <el-icon><UserFilled /></el-icon>
                <span>个人中心</span>
              </template>
              <el-menu-item index="/user/info">
                <el-icon><User /></el-icon>
                <span>基本资料</span>
              </el-menu-item>
              <el-menu-item index="/user/resetPassword">
                <el-icon><EditPen /></el-icon>
                <span>重置密码</span>
              </el-menu-item>
            </el-sub-menu>
          </el-menu>
        </div>
      </el-aside>

      <!-- 右侧主体 -->
      <el-container class="main-area">
        <!-- 顶栏玻璃卡片 -->
        <el-header class="glass-header">
          <div class="welcome-text">
            欢迎：<strong>{{ userInfoStore.userInfo.username }}</strong>
          </div>
          <el-dropdown placement="bottom-end" @command="handleCommand" trigger="click">
            <span class="user-avatar-box">
              <el-avatar
                :size="36"
                :src="userInfoStore.userInfo.avatar ? userInfoStore.userInfo.avatar : avatar"
                class="avatar-img"
              />
              <el-icon class="arrow-icon"><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="info" :icon="User">基本资料</el-dropdown-item>
                <el-dropdown-item command="resetPassword" :icon="EditPen">重置密码</el-dropdown-item>
                <el-dropdown-item command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-header>

        <!-- 内容区带玻璃质感 -->
        <el-main class="glass-main">
          <router-view />
        </el-main>

        <!-- 底部 -->
        <el-footer class="glass-footer">
          <span>后台管理系统 ©2024</span>
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<style lang="scss" scoped>
/* ========== 整体外壳 & 背景光晕 ========== */
.app-shell {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  position: relative;
  background: linear-gradient(145deg, #e9eef6 0%, #dce3ed 25%, #eef1f7 55%, #e3e8f3 80%, #dfe5f0 100%);
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 背景装饰光球 */
.bg-orb {
  position: fixed;
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
  filter: blur(40px);
}
.orb-1 {
  width: 320px; height: 320px;
  background: radial-gradient(circle, rgba(139, 158, 255, 0.18) 0%, transparent 70%);
  top: -80px; right: -60px;
  animation: orbFloatA 12s ease-in-out infinite;
}
.orb-2 {
  width: 260px; height: 260px;
  background: radial-gradient(circle, rgba(120, 140, 220, 0.12) 0%, transparent 70%);
  bottom: -60px; left: 50%;
  animation: orbFloatB 14s ease-in-out infinite;
}
.orb-3 {
  width: 200px; height: 200px;
  background: radial-gradient(circle, rgba(180, 195, 240, 0.14) 0%, transparent 70%);
  top: 40%; left: -40px;
  animation: orbFloatA 10s ease-in-out infinite reverse;
}

@keyframes orbFloatA {
  0%,100% { transform: translate(0,0) scale(1); }
  33% { transform: translate(15px,-12px) scale(1.05); }
  66% { transform: translate(-10px,10px) scale(0.95); }
}
@keyframes orbFloatB {
  0%,100% { transform: translate(0,0) scale(1); }
  50% { transform: translate(-20px,15px) scale(1.04); }
}

/* ========== 主布局 ========== */
.layout-container {
  height: 100vh;
  position: relative;
  z-index: 1;
  padding: 12px;
  box-sizing: border-box;
  gap: 12px;
}

/* ========== 左侧玻璃卡片 ========== */
.glass-aside {
  background: rgba(255, 255, 255, 0.75) !important;
  backdrop-filter: blur(28px);
  -webkit-backdrop-filter: blur(28px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.65);
  box-shadow: 0 8px 32px rgba(50, 60, 80, 0.08), inset 0 1px 0 rgba(255,255,255,0.5);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: all 0.3s ease;
}

.aside-logo {
  height: 90px;
  background: url('@/assets/login_title.png') no-repeat center / 100px auto;
  flex-shrink: 0;
  margin: 12px 0 8px;
  opacity: 0.9;
}

.menu-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px 16px;
}

/* 现代化菜单样式 */
.modern-menu {
  border-right: none !important;
  background: transparent !important;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    border-radius: 14px;
    margin-bottom: 4px;
    height: 44px;
    line-height: 44px;
    transition: all 0.25s ease;
    font-weight: 500;
    color: #4a5568;

    &:hover {
      background: rgba(91, 127, 255, 0.08) !important;
      color: #5b7fff !important;
      transform: translateX(4px);
    }
  }

  :deep(.el-menu-item.is-active) {
    background: linear-gradient(135deg, rgba(91,127,255,0.15) 0%, rgba(115,140,255,0.12) 100%) !important;
    color: #5b7fff !important;
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(91,127,255,0.12);
  }

  :deep(.el-sub-menu .el-menu) {
    background: transparent !important;
    padding-left: 8px;
  }
}

/* ========== 右侧主体区 ========== */
.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}

/* ========== 顶栏玻璃卡片 ========== */
.glass-header {
  background: rgba(255, 255, 255, 0.7) !important;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 4px 20px rgba(50, 60, 80, 0.06), inset 0 1px 0 rgba(255,255,255,0.4);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
  min-height: 60px;
}

.welcome-text {
  font-size: 15px;
  color: #3a4556;
  letter-spacing: 0.3px;
  strong {
    color: #5b7fff;
    font-weight: 700;
  }
}

.user-avatar-box {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 30px;
  transition: background 0.25s;
  gap: 6px;

  &:hover {
    background: rgba(91, 127, 255, 0.06);
  }
}
.avatar-img {
  border: 2px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: transform 0.2s;
  &:hover { transform: scale(1.05); }
}
.arrow-icon {
  color: #8894a8;
  font-size: 14px;
}

/* ========== 内容区玻璃卡片 ========== */
.glass-main {
  background: rgba(255, 255, 255, 0.65) !important;
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.55);
  box-shadow: 0 8px 32px rgba(50, 60, 80, 0.06), inset 0 1px 0 rgba(255,255,255,0.3);
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

/* ========== 底部卡片 ========== */
.glass-footer {
  background: rgba(255, 255, 255, 0.55) !important;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 4px 16px rgba(50, 60, 80, 0.04);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #6b7685;
  height: 48px;
  min-height: 48px;
  letter-spacing: 0.3px;
}

/* ========== 响应式微调 ========== */
@media (max-width: 768px) {
  .layout-container {
    flex-direction: column;
    padding: 8px;
    gap: 8px;
  }
  .glass-aside {
    width: 100% !important;
    height: auto;
    flex-direction: row;
    border-radius: 16px;
    padding: 8px;
  }
  .main-area {
    gap: 8px;
  }
  .glass-header, .glass-main, .glass-footer {
    border-radius: 14px;
  }
}
</style>