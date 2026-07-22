<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { loginService } from '@/api/user'

const router = useRouter()
const form = ref({
  loginName: 'admin',
  password: 'admin'
})
const loading = ref(false)

// 修改后（只改了 try 里面的 3 行）
const handleLogin = async () => {
  if (!form.value.loginName || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await loginService(form.value.loginName, form.value.password)  // 接收返回值
    localStorage.setItem('userInfo', JSON.stringify(res.data))                 // 存入 localStorage
    ElMessage.success('登录成功')
    router.push('/user/list')
  } catch (e) {
    console.log(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-container">
    <!-- 背景装饰光晕 -->
    <div class="bg-orb orb-1"></div>
    <div class="bg-orb orb-2"></div>
    <div class="bg-orb orb-3"></div>
    <div class="bg-orb orb-4"></div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- 头像装饰 -->
      <div class="avatar-circle">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" class="avatar-icon">
          <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
          <circle cx="12" cy="7" r="4"/>
        </svg>
      </div>

      <!-- 标题区 -->
      <div class="title-area">
        <h2 class="main-title">欢迎回来</h2>
        <p class="sub-title">登录您的账号以继续</p>
      </div>

      <!-- 表单 -->
      <el-form label-position="top" class="login-form">
        <el-form-item label="用户名">
          <el-input
            v-model="form.loginName"
            placeholder="请输入用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
      </el-form>

      <!-- 登录按钮 -->
      <button
        class="login-btn"
        :class="{ 'is-loading': loading }"
        :disabled="loading"
        @click="handleLogin"
      >
        <span v-if="!loading">登 录</span>
        <span v-else class="loading-dots">
          <i></i><i></i><i></i>
        </span>
      </button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
/* ========== 容器 & 背景 ========== */
.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, #e9eef6 0%, #dce3ed 25%, #eef1f7 55%, #e3e8f3 80%, #dfe5f0 100%);
  position: relative;
  overflow: hidden;
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', sans-serif;
}

/* ========== 背景装饰光晕 ========== */
.bg-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
}
.orb-1 {
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(139, 158, 255, 0.22) 0%, transparent 70%);
  top: -120px;
  right: -100px;
  animation: floatA 10s ease-in-out infinite;
}
.orb-2 {
  width: 350px;
  height: 350px;
  background: radial-gradient(circle, rgba(167, 184, 255, 0.18) 0%, transparent 70%);
  bottom: -100px;
  left: -80px;
  animation: floatB 12s ease-in-out infinite;
}
.orb-3 {
  width: 260px;
  height: 260px;
  background: radial-gradient(circle, rgba(120, 140, 220, 0.14) 0%, transparent 70%);
  top: 50%;
  left: 55%;
  animation: floatC 14s ease-in-out infinite;
}
.orb-4 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(180, 195, 240, 0.16) 0%, transparent 70%);
  bottom: 25%;
  right: 15%;
  animation: floatA 11s ease-in-out infinite reverse;
}

@keyframes floatA {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(20px, -15px) scale(1.04); }
  66% { transform: translate(-10px, 10px) scale(0.96); }
}
@keyframes floatB {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(-18px, 12px) scale(1.03); }
  66% { transform: translate(12px, -8px) scale(0.97); }
}
@keyframes floatC {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-15px, -20px) scale(1.05); }
}

/* ========== 登录卡片 ========== */
.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 44px 40px 38px;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.7);
  box-shadow:
    0 8px 48px rgba(60, 72, 100, 0.10),
    0 2px 8px rgba(60, 72, 100, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  animation: cardIn 0.55s cubic-bezier(0.23, 1, 0.32, 1) both;
}

@keyframes cardIn {
  from {
    opacity: 0;
    transform: translateY(28px) scale(0.97);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* ========== 头像装饰圈 ========== */
.avatar-circle {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #eef2ff, #dce4ff);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  box-shadow: 0 4px 16px rgba(91, 127, 255, 0.15);
}
.avatar-icon {
  width: 26px;
  height: 26px;
  color: #5b7fff;
}

/* ========== 标题区 ========== */
.title-area {
  text-align: center;
  margin-bottom: 28px;
}
.main-title {
  font-size: 26px;
  font-weight: 700;
  color: #1e2a3a;
  margin: 0 0 6px;
  letter-spacing: 0.5px;
}
.sub-title {
  font-size: 14px;
  color: #8c94a4;
  margin: 0;
  font-weight: 400;
}

/* ========== 表单 ========== */
.login-form {
  /* 调整 label 样式 */
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }
  :deep(.el-form-item__label) {
    font-size: 13px;
    color: #5a6270;
    font-weight: 500;
    padding-bottom: 6px;
    letter-spacing: 0.3px;
  }
  /* 输入框圆润化 */
  :deep(.el-input--large .el-input__wrapper) {
    border-radius: 14px;
    background: #f4f6fa;
    box-shadow: 0 0 0 1px #e2e6ef inset;
    transition: all 0.28s ease;
    padding-left: 14px;
    padding-right: 14px;
  }
  :deep(.el-input--large .el-input__wrapper:hover) {
    background: #eff1f7;
    box-shadow: 0 0 0 1px #c8cfe0 inset;
  }
  :deep(.el-input--large .el-input__wrapper.is-focus) {
    background: #fff;
    box-shadow: 0 0 0 2px #5b7fff inset;
  }
  /* 输入框内文字 */
  :deep(.el-input__inner) {
    font-size: 15px;
    color: #1e2a3a;
  }
  :deep(.el-input__inner::placeholder) {
    color: #b4bac8;
    font-weight: 400;
  }
  /* 前缀图标 */
  :deep(.el-input__prefix) {
    color: #a8b0c0;
    transition: color 0.28s;
  }
  :deep(.el-input__wrapper.is-focus .el-input__prefix) {
    color: #5b7fff;
  }
  /* 密码可见切换图标 */
  :deep(.el-input__suffix) {
    color: #a8b0c0;
  }
}

/* ========== 登录按钮 ========== */
.login-btn {
  display: block;
  width: 100%;
  height: 48px;
  border: none;
  border-radius: 26px;
  background: linear-gradient(135deg, #5b7fff 0%, #738bff 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  cursor: pointer;
  margin-top: 6px;
  transition: all 0.3s ease;
  box-shadow: 0 6px 20px rgba(91, 127, 255, 0.30);
  position: relative;
  overflow: hidden;
  user-select: none;

  /* 按钮光泽 */
  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: -60%;
    width: 50%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255,255,255,0.15), transparent);
    transform: skewX(-20deg);
    transition: left 0.6s;
  }

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 8px 28px rgba(91, 127, 255, 0.40);
    background: linear-gradient(135deg, #6c8cff 0%, #8098ff 100%);
    &::after { left: 120%; }
  }

  &:active {
    transform: translateY(0) scale(0.985);
    box-shadow: 0 4px 14px rgba(91, 127, 255, 0.25);
    transition: all 0.1s ease;
  }

  &:disabled {
    cursor: not-allowed;
    opacity: 0.75;
    transform: none;
    box-shadow: 0 4px 14px rgba(91, 127, 255, 0.20);
    &::after { display: none; }
  }

  /* loading 状态 */
  &.is-loading {
    pointer-events: none;
  }
}

/* loading 小点动画 */
.loading-dots {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  i {
    display: block;
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: #fff;
    animation: dotBounce 1.2s ease-in-out infinite;
    &:nth-child(2) { animation-delay: 0.15s; }
    &:nth-child(3) { animation-delay: 0.3s; }
  }
}
@keyframes dotBounce {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

/* ========== 响应式 ========== */
@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 32px 24px 28px;
    border-radius: 22px;
  }
  .main-title { font-size: 22px; }
  .orb-1, .orb-2 { display: none; }
}
</style>