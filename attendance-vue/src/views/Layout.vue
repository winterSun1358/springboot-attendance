<template>
  <el-container style="height: 100vh;">
    <!-- 侧边栏 -->
    <el-aside width="200px" style="background-color: #2e3b4e;">
      <el-menu
        default-active="2"
        class="el-menu-vertical-demo"
        background-color="#2e3b4e"
        text-color="#fff"
        active-text-color="#ffd04b"
        @select="handleMenuSelect" 
      >
        <el-menu-item index="1">
          <el-icon><User /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
        <el-menu-item index="2"> <!-- 打卡管理，默认选中 -->
          <el-icon><Calendar /></el-icon>
          <template #title>打卡管理</template>
        </el-menu-item>
        <el-menu-item index="3">
          <el-icon><Document /></el-icon>
          <template #title>请假申请</template>
        </el-menu-item>
        <el-menu-item index="4">
          <el-icon><DataBoard /></el-icon>
          <template #title>考勤记录</template>
        </el-menu-item>
        <el-menu-item index="5" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <template #title>退出登录</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header style="text-align: right; font-size: 12px">
        <el-dropdown>
          <i class="el-icon-setting" style="margin-right: 15px"></i>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>查看个人信息</el-dropdown-item>
              <el-dropdown-item>修改密码</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <span>欢迎您：{{ userStore.username }}</span>
      </el-header>
      <el-main>
        <!-- 子路由出口：显示打卡/请假等页面 -->
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useUserStore } from '../store/user';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { User, Calendar, Document, DataBoard, SwitchButton } from '@element-plus/icons-vue';

const userStore = useUserStore();
const router = useRouter();

// 菜单选择事件：跳转对应路由
const handleMenuSelect = (index) => {
  switch(index) {
    case '1':
      router.push('/profile');
      break;
    case '2':
      router.push('/checkin'); // 跳转到打卡管理页面
      break;
    case '3':
      router.push('/leave')// 后续实现请假申请路由
      break;
    case '4':
      router.push('/report');
      break;
  }
};

// 退出登录
const handleLogout = () => {
  userStore.logout();
  ElMessage.success('退出成功');
  router.push('/login');
};
</script>

<style scoped>
.el-header {
  background-color: #fff;
  color: #333;
  line-height: 60px;
  border-bottom: 1px solid #e6e6e6;
}
.el-aside {
  color: #333;
}
</style>