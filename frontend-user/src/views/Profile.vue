<template>
  <div class="page-container profile-page">
    <div class="profile-header card">
      <el-avatar :size="80" :src="userStore.userInfo.avatar">
        {{ userStore.userInfo.nickname?.charAt(0) || 'U' }}
      </el-avatar>
      <div class="user-info">
        <h2>{{ userStore.userInfo.nickname || userStore.userInfo.username }}</h2>
        <p>@{{ userStore.userInfo.username }}</p>
      </div>
    </div>
    
    <div class="menu-list">
      <div class="menu-item card" @click="showPasswordDialog = true">
        <el-icon><Lock /></el-icon>
        <span>修改密码</span>
        <el-icon class="arrow"><ArrowRight /></el-icon>
      </div>
      
      <div class="menu-item card" @click="$router.push('/knowledge')">
        <el-icon><Reading /></el-icon>
        <span>睡眠知识</span>
        <el-icon class="arrow"><ArrowRight /></el-icon>
      </div>
      
      <div class="menu-item card danger" @click="handleLogout">
        <el-icon><SwitchButton /></el-icon>
        <span>退出登录</span>
        <el-icon class="arrow"><ArrowRight /></el-icon>
      </div>
    </div>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" width="340px" :show-close="false" :append-to-body="true" class="password-dialog" align-center>
      <template #header>
        <div class="dialog-header">
          <el-icon class="header-icon"><Lock /></el-icon>
          <span>修改密码</span>
        </div>
      </template>
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top" class="password-form">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" class="round-input" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" class="round-input" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" class="round-input" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button round @click="showPasswordDialog = false">取消</el-button>
          <el-button type="primary" round :loading="changingPassword" @click="handleChangePassword">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const showPasswordDialog = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref()

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

async function handleChangePassword() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  changingPassword.value = true
  try {
    await changePassword({
      oldPassword: btoa(passwordForm.oldPassword),
      newPassword: btoa(passwordForm.newPassword)
    })
    ElMessage.success('密码修改成功')
    showPasswordDialog.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    changingPassword.value = false
  }
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.profile-page {
  padding-top: $spacing-lg;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: $spacing-lg;
  padding: $spacing-lg;
  margin-bottom: $spacing-lg;
  
  .user-info {
    h2 {
      font-size: $font-size-xl;
      color: $text-primary;
      margin-bottom: $spacing-xs;
    }
    
    p {
      font-size: $font-size-sm;
      color: $text-muted;
    }
  }
}

.menu-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  padding: $spacing-md;
  cursor: pointer;
  
  .el-icon {
    font-size: 20px;
    color: $primary-light;
  }
  
  span {
    flex: 1;
    font-size: $font-size-base;
    color: $text-primary;
  }
  
  .arrow {
    color: $text-muted;
  }
  
  &.danger {
    .el-icon:first-child {
      color: $danger-color;
    }
    
    span {
      color: $danger-color;
    }
  }
}

.password-dialog {
  .dialog-header {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    font-size: $font-size-lg;
    font-weight: 600;
    color: $text-primary;
    
    .header-icon {
      font-size: 22px;
      color: $primary-light;
    }
  }
  
  .password-form {
    :deep(.el-form-item) {
      margin-bottom: 12px;
    }
    
    :deep(.el-form-item__label) {
      padding-bottom: 4px;
    }
    
    .round-input {
      :deep(.el-input__wrapper) {
        border-radius: 20px;
      }
    }
  }
  
  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: $spacing-sm;
    padding-top: 4px;
  }
}
</style>
