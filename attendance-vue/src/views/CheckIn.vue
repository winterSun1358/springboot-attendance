<template>
  <div class="checkin-container">
    <!-- 今日打卡区域 -->
    <el-card class="checkin-card">
      <template #header>
        <div class="card-header">
          <span>今日打卡</span>
          <span class="current-date">{{ currentDate }}</span>
        </div>
      </template>

      <div class="checkin-status">
        <!-- 上班打卡模块 -->
        <div class="checkin-item">
          <div class="type-label">上班打卡</div>
          <div v-if="workInChecked" class="status success">
            <el-icon size="30"><CircleCheck /></el-icon>
            <p>已打卡</p>
            <p class="checkin-time">{{ workInTime }}</p>
          </div>
          <div v-else class="status normal">
            <el-icon size="30"><Clock /></el-icon>
            <p>未打卡</p>
            <el-button 
              type="primary" 
              size="default" 
              @click="handleCheckIn('WORK_IN')"
              :loading="checkingIn"
              :disabled="checkingIn"
            >
              立即打卡
            </el-button>
          </div>
        </div>

        <!-- 下班打卡模块 -->
        <div class="checkin-item">
          <div class="type-label">下班打卡</div>
          <div v-if="workOutChecked" class="status success">
            <el-icon size="30"><CircleCheck /></el-icon>
            <p>已打卡</p>
            <p class="checkin-time">{{ workOutTime }}</p>
          </div>
          <div v-else class="status normal">
            <el-icon size="30"><Clock /></el-icon>
            <p>未打卡</p>
            <el-button 
              type="primary" 
              size="default" 
              @click="handleCheckIn('WORK_OUT')"
              :loading="checkingIn"
              :disabled="checkingIn || !workInChecked"
            >
              立即打卡
            </el-button>
            <p class="tips" v-if="!workInChecked">需先完成上班打卡</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 历史打卡记录区域 -->
    <el-card class="record-card">
      <template #header>
        <div class="card-header">
          <span>历史打卡记录</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="选择开始日期"
            end-placeholder="选择结束日期"
            @change="getHistoryCheckInRecord" 
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            unlink-panels 
          />
        </div>
      </template>

      <el-table :data="checkinRecord" style="width: 100%">
        <el-table-column prop="id" label="记录ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="checkDate" label="打卡日期" width="120" />
        <el-table-column prop="type" label="打卡类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.type === 'WORK_IN'" type="primary">上班</el-tag>
            <el-tag v-else type="success">下班</el-tag>
          </template>
        </el-table-column>
        <el-table-column 
          prop="checkTime" 
          label="打卡时间" 
          width="200"
          :formatter="formatDateTime"
        />
      </el-table>

      <el-pagination
        v-if="checkinRecord.length > 0"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="checkinRecord.length"
        style="margin-top: 20px; text-align: right"
      >
      </el-pagination>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { CircleCheck, Clock } from '@element-plus/icons-vue';
import request from '../utils/request';

// 响应式数据
const checkingIn = ref(false); // 打卡按钮加载状态
const workInChecked = ref(false); // 上班是否已打卡（仅今日）
const workOutChecked = ref(false); // 下班是否已打卡（仅今日）
const workInTime = ref(''); // 上班打卡时间（仅今日）
const workOutTime = ref(''); // 下班打卡时间（仅今日）
const checkinRecord = ref([]); // 历史打卡记录
const currentPage = ref(1); // 当前页码
const pageSize = ref(10); // 每页条数
const dateRange = ref([]); // 时间范围筛选

// 计算属性：当前日期
const currentDate = computed(() => {
  const now = new Date();
  return now.toLocaleDateString('zh-CN', { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long'
  });
});

// 格式化时间
const formatDateTime = (row) => {
  if (!row.checkTime) return '-';
  const date = new Date(row.checkTime);
  return date.toLocaleString('zh-CN');
};

// 核心：打卡操作（对接后端分类型接口）
const handleCheckIn = async (type) => {
  checkingIn.value = true;
  try {
    // 调用后端打卡接口，传递type参数
    const res = await request.post('/checkin', { type });
    
    // 打卡成功：更新今日状态
    ElMessage.success(`${type === 'WORK_IN' ? '上班' : '下班'}打卡成功！`);
    if (type === 'WORK_IN') {
      workInChecked.value = true;
      workInTime.value = formatDateTime(res);
    } else {
      workOutChecked.value = true;
      workOutTime.value = formatDateTime(res);
    }
    
    // 刷新历史记录（不影响今日状态）
    getHistoryCheckInRecord();
  } catch (error) {
    // 后端返回的业务异常（重复打卡、非今日打卡等）
    ElMessage.error(error.response?.data?.message || `${type === 'WORK_IN' ? '上班' : '下班'}打卡失败`);
  } finally {
    checkingIn.value = false;
  }
};

// 单独获取今日打卡状态（仅初始化/打卡后调用）
const getTodayCheckInStatus = async () => {
  try {
    // 调用后端查询接口（默认查近一个月，包含今日）
    const res = await request.get('/checkin');
    
    // 解析今日打卡状态（仅处理今日数据）
    const today = new Date().toLocaleDateString();
    workInChecked.value = false;
    workOutChecked.value = false;
    workInTime.value = '';
    workOutTime.value = '';

    res.forEach(item => {
      const recordDate = new Date(item.checkDate || item.checkTime).toLocaleDateString();
      if (recordDate === today) {
        if (item.type === 'WORK_IN') {
          workInChecked.value = true;
          workInTime.value = formatDateTime(item);
        } else if (item.type === 'WORK_OUT') {
          workOutChecked.value = true;
          workOutTime.value = formatDateTime(item);
        }
      }
    });
  } catch (error) {
    ElMessage.error('获取今日打卡状态失败：' + (error.message || '网络异常'));
  }
};

// 单独获取历史打卡记录（筛选日期时调用，不影响今日状态）
const getHistoryCheckInRecord = async () => {
  try {
    // 构造时间参数
    let params = {};
    if (dateRange.value && dateRange.value.length === 2) {
      // 转换为后端需要的ISO格式时间（结束日期加一天，确保包含当天）
      const start = new Date(dateRange.value[0]);
      const end = new Date(dateRange.value[1]);
      end.setDate(end.getDate() + 1); // 解决结束日期不包含当天的问题
      
      params.start = start.toISOString();
      params.end = end.toISOString();
    }

    // 调用后端查询接口
    const res = await request.get('/checkin', { params });
    checkinRecord.value = res;
  } catch (error) {
    ElMessage.error('获取打卡记录失败：' + (error.message || '网络异常'));
  }
};

// 分页方法（前端分页）
const handleSizeChange = (val) => {
  pageSize.value = val;
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
};

// 页面挂载时加载数据
onMounted(() => {
  getTodayCheckInStatus(); // 仅加载今日状态
  getHistoryCheckInRecord(); // 加载历史记录（默认近一个月）
});
</script>

<style scoped>
.checkin-container {
  padding: 20px;
}
.checkin-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.current-date {
  color: #666;
  font-size: 14px;
}
.checkin-status {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 40px 0;
}
.checkin-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 40%;
}
.type-label {
  font-size: 18px;
  margin-bottom: 15px;
  font-weight: 600;
}
.status {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.status p {
  margin: 10px 0;
  font-size: 16px;
}
.status.success {
  color: #67c23a;
}
.status.normal {
  color: #909399;
}
.checkin-time {
  font-size: 14px;
  color: #666;
}
.tips {
  font-size: 12px;
  color: #f56c6c;
  margin-top: 8px;
}
.record-card {
  margin-top: 20px;
}
</style>