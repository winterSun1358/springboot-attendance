<template>
  <div class="report-container">
    <!-- 标题与筛选区 -->
    <div class="header-bar">
      <h2>个人考勤记录</h2>
      <div class="filter-group">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="getReportData"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          :disabled-date="disabledFutureDate"
        />
        <el-button type="primary" @click="exportExcel" :loading="exporting">
          <el-icon><Download /></el-icon>导出Excel
        </el-button>
      </div>
    </div>

    <!-- 用户信息卡片 -->
    <el-card class="user-card">
      <template #header>
        <span>用户信息</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">{{ userInfo.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ userInfo.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="统计周期">{{ dateRangeText }}</el-descriptions-item>
        <el-descriptions-item label="总打卡天数">{{ statistics.checkinDays }} 天</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 考勤明细表格 -->
    <el-card class="detail-card">
      <template #header>
        <span>考勤明细</span>
      </template>
      <el-table :data="dailyDetail" border stripe style="width: 100%">
        <el-table-column prop="date" label="打卡日期" width="120" />
        <el-table-column prop="workInTime" label="上班打卡时间" width="180">
          <template #default="scope">
            {{ scope.row.workInTime || '未打卡' }}
          </template>
        </el-table-column>
        <el-table-column prop="workOutTime" label="下班打卡时间" width="180">
          <template #default="scope">
            {{ scope.row.workOutTime || '未打卡' }}
          </template>
        </el-table-column>
        <el-table-column prop="workHours" label="上班时长(小时)" width="150">
          <template #default="scope">
            {{ scope.row.workHours || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="打卡状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 'complete'" type="success">完整</el-tag>
            <el-tag v-else-if="scope.row.status === 'partial'" type="warning">部分</el-tag>
            <el-tag v-else type="danger">未打卡</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="dailyDetail.length > 0"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="dailyDetail.length"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { Download } from '@element-plus/icons-vue';
import request from '../utils/request';

// 响应式数据
const dateRange = ref([]);
const userInfo = ref({ id: '', username: '' });
const dailyDetail = ref([]);
const statistics = ref({ checkinDays: 0 });
const currentPage = ref(1);
const pageSize = ref(10);
const exporting = ref(false);

// 禁止选择未来日期
const disabledFutureDate = (time) => {
  return time.getTime() > Date.now();
};

// 格式化日期文本
const dateRangeText = computed(() => {
  if (!dateRange.value || dateRange.value.length < 2) {
    return '未选择';
  }
  return `${dateRange.value[0]} 至 ${dateRange.value[1]}`;
});

// 获取用户信息（从后端接口）
const getUserInfo = async () => {
  try {
    const res = await request.get('/user/info');
    userInfo.value = {
      id: res.id,
      username: res.username
    };
  } catch (error) {
    ElMessage.warning('获取用户信息失败，将使用默认值');
    userInfo.value = { id: '', username: '未知用户' };
  }
};

// 获取考勤数据
const getReportData = async () => {
  if (!dateRange.value || dateRange.value.length < 2) {
    ElMessage.warning('请选择起止日期');
    return;
  }

  try {
    // 调用打卡记录接口获取原始数据
    const params = {
      start: new Date(dateRange.value[0]).toISOString(),
      end: new Date(dateRange.value[1]).toISOString()
    };
    const res = await request.get('/checkin', { params });

    // 处理数据：按日期分组，计算时长
    const dateMap = {};
    res.forEach(item => {
      const date = new Date(item.checkDate || item.checkTime).toISOString().split('T')[0];
      if (!dateMap[date]) {
        dateMap[date] = {
          date,
          workInTime: '',
          workOutTime: '',
          workHours: 0,
          status: 'none'
        };
      }

      // 格式化时间
      const timeStr = new Date(item.checkTime).toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      });

      if (item.type === 'WORK_IN') {
        dateMap[date].workInTime = timeStr;
      } else if (item.type === 'WORK_OUT') {
        dateMap[date].workOutTime = timeStr;
      }

      // 计算时长（仅当有上班和下班时间时）
      if (dateMap[date].workInTime && dateMap[date].workOutTime) {
        const inTime = new Date(`${date} ${dateMap[date].workInTime}`);
        const outTime = new Date(`${date} ${dateMap[date].workOutTime}`);
        const hours = ((outTime - inTime) / (1000 * 60 * 60)).toFixed(1);
        dateMap[date].workHours = hours;
        dateMap[date].status = 'complete';
      } else if (dateMap[date].workInTime || dateMap[date].workOutTime) {
        dateMap[date].status = 'partial';
      }
    });

    // 转换为数组并统计打卡天数
    dailyDetail.value = Object.values(dateMap);
    statistics.value.checkinDays = dailyDetail.value.filter(item => item.status === 'complete').length;
  } catch (error) {
    ElMessage.error('获取考勤数据失败：' + error.message);
  }
};

// 导出Excel
const exportExcel = async () => {
  if (!dateRange.value || dateRange.value.length < 2) {
    ElMessage.warning('请选择起止日期');
    return;
  }

  exporting.value = true;
  try {
    const res = await request.get('/report/checkin/excel', {
      params: {
        start: dateRange.value[0],
        end: dateRange.value[1]
      },
      responseType: 'blob'
    });

    // 下载文件
    const blob = new Blob([res], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `考勤记录_${userInfo.value.username}_${dateRange.value[0]}_${dateRange.value[1]}.xlsx`;
    a.click();
    window.URL.revokeObjectURL(url);
    ElMessage.success('Excel导出成功');
  } catch (error) {
    ElMessage.error('导出失败：' + (error.response?.data?.message || error.message));
  } finally {
    exporting.value = false;
  }
};

// 分页方法
const handleSizeChange = (val) => {
  pageSize.value = val;
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
};

// 初始化
onMounted(() => {
  // 默认选择近一个月
  const end = new Date();
  const start = new Date();
  start.setMonth(start.getMonth() - 1);
  dateRange.value = [
    start.toISOString().split('T')[0],
    end.toISOString().split('T')[0]
  ];
  
  getUserInfo();
  getReportData();
});
</script>

<style scoped>
.report-container {
  padding: 20px;
}
.header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.header-bar h2 {
  margin: 0;
  color: #303133;
}
.filter-group {
  display: flex;
  gap: 10px;
  align-items: center;
}
.user-card {
  margin-bottom: 20px;
}
.detail-card {
  margin-top: 20px;
}
:deep(.el-descriptions) {
  margin-top: 10px;
}
</style>