<template>
  <div class="profile-container">
    <!-- 基本信息 -->
    <el-card class="info-card">
      <template #header>
        <span>基本信息</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ userInfo.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="userInfo.role === 'ADMIN' ? 'danger' : 'primary'">
            {{ userInfo.role === 'ADMIN' ? '管理员' : '普通员工' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 考勤摘要 -->
    <el-card class="summary-card">
      <template #header>
        <span>本月考勤摘要</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-value">{{ summary.checkinDays }}</div>
            <div class="stat-label">出勤天数</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-value">{{ summary.leaveCount }}</div>
            <div class="stat-label">请假次数</div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <div class="stat-value">{{ summary.totalHours }}</div>
            <div class="stat-label">总工时(h)</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 修改密码 -->
    <el-card class="password-card">
      <template #header>
        <span>修改密码</span>
      </template>
      <el-form
        ref="pwdFormRef"
        :model="pwdForm"
        :rules="pwdRules"
        label-width="100px"
        style="max-width: 400px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChangePassword" :loading="changing">确认修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import request from '../utils/request';

const userInfo = ref({ username: '', role: '' });
const summary = reactive({ checkinDays: 0, leaveCount: 0, totalHours: 0 });
const pwdFormRef = ref(null);
const changing = ref(false);

const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
};

// 加载用户信息
const loadUserInfo = async () => {
  const res = await request.get('/user/info');
  userInfo.value = { username: res.username, role: res.role };
};

// 加载本月考勤摘要
const loadSummary = async () => {
  const now = new Date();
  const start = new Date(now.getFullYear(), now.getMonth(), 1);
  const end = new Date();

  try {
    // 打卡记录
    const checkins = await request.get('/checkin', {
      params: { start: start.toISOString(), end: end.toISOString() }
    });

    // 按日期分组
    const dateMap = {};
    checkins.forEach(item => {
      const date = item.checkDate || new Date(item.checkTime).toISOString().split('T')[0];
      if (!dateMap[date]) dateMap[date] = { in: null, out: null };
      if (item.type === 'WORK_IN') dateMap[date].in = new Date(item.checkTime);
      if (item.type === 'WORK_OUT') dateMap[date].out = new Date(item.checkTime);
    });

    let totalMs = 0;
    Object.values(dateMap).forEach(d => {
      if (d.in && d.out) {
        totalMs += d.out - d.in;
      }
    });

    summary.checkinDays = Object.values(dateMap).filter(d => d.in && d.out).length;
    summary.totalHours = (totalMs / 3600000).toFixed(1);

    // 请假记录
    const leaves = await request.get('/leave');
    summary.leaveCount = leaves.filter(l => {
      const lStart = new Date(l.start || l.startTime);
      return lStart >= start;
    }).length;
  } catch {
    // 摘要加载失败不影响页面
  }
};

// 修改密码
const handleChangePassword = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false);
  if (!valid) return;

  changing.value = true;
  try {
    await request.put('/user/password', {
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    });
    ElMessage.success('密码修改成功，请重新登录');
    localStorage.removeItem('token');
    setTimeout(() => window.location.href = '/login', 1500);
  } catch {
    // 错误由拦截器处理
  } finally {
    changing.value = false;
  }
};

onMounted(() => {
  loadUserInfo();
  loadSummary();
});
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}
.info-card,
.password-card {
  margin-bottom: 20px;
}
.summary-card {
  margin-bottom: 20px;
}
.stat-item {
  text-align: center;
  padding: 20px 0;
}
.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #409eff;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}
</style>
