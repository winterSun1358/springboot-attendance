<template>
  <el-container style="height: 100vh;">
    <el-aside width="200px" style="background-color: #1d1e2c;">
      <div class="logo">
        <span>管理控制台</span>
      </div>
      <el-menu
        :default-active="activeIndex"
        background-color="#1d1e2c"
        text-color="#a0a3bd"
        active-text-color="#fff"
        @select="handleMenuSelect"
      >
        <el-menu-item index="1">
          <el-icon><User /></el-icon>
          <template #title>员工管理</template>
        </el-menu-item>
        <el-menu-item index="2">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>考勤统计</template>
        </el-menu-item>
        <el-menu-item index="3">
          <el-icon><Download /></el-icon>
          <template #title>报表导出</template>
        </el-menu-item>
        <el-menu-item index="4">
          <el-icon><CircleCheck /></el-icon>
          <template #title>审批管理</template>
        </el-menu-item>
        <el-menu-item index="5" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <template #title>退出登录</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header>
        <div class="header-right">
          <el-tag type="danger" size="small" style="margin-right: 12px;">管理员</el-tag>
          <span>{{ userStore.username }}</span>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue';
import { useUserStore } from '../store/user';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { User, DataAnalysis, Download, SwitchButton, CircleCheck } from '@element-plus/icons-vue';

const userStore = useUserStore();
const router = useRouter();
const route = useRoute();

const menuMap = { '1': '/admin/employees', '2': '/admin/stats', '3': '/admin/export', '4': '/admin/approval' };
const routeIndexMap = Object.fromEntries(Object.entries(menuMap).map(([k, v]) => [v, k]));

const activeIndex = ref(routeIndexMap[route.path] || '1');

const handleMenuSelect = (index) => {
  if (index === '5') return;
  activeIndex.value = index;
  router.push(menuMap[index]);
};

const handleLogout = () => {
  userStore.logout();
  ElMessage.success('退出成功');
  router.push('/login');
};
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.el-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  border-bottom: 1px solid #f0f0f0;
  height: 56px;
}
.header-right {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #333;
}
.el-aside {
  overflow: hidden;
}
.el-menu {
  border-right: none;
}
.el-menu-item.is-active {
  background-color: #409eff !important;
  border-radius: 6px;
  margin: 4px 8px;
}
.el-menu-item {
  margin: 4px 8px;
  border-radius: 6px;
}
</style>
