<template>
  <div class="page-container">
    <div class="page-header">
      <h2>考勤统计</h2>
      <div class="filter-group">
        <el-date-picker
          v-model="selectedMonth"
          type="month"
          placeholder="选择月份"
          format="YYYY年MM月"
          value-format="YYYY-MM"
          @change="loadStats"
        />
      </div>
    </div>

    <el-card>
      <el-table :data="stats" stripe v-loading="loading" style="width: 100%" :default-sort="{ prop: 'totalHours', order: 'descending' }">
        <el-table-column type="index" label="排名" width="80" align="center" />
        <el-table-column prop="username" label="员工姓名" min-width="150" />
        <el-table-column prop="checkinDays" label="出勤天数" width="120" align="center">
          <template #default="{ row }">
            <span>{{ row.checkinDays }} 天</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalHours" label="总工时" width="140" align="center" sortable>
          <template #default="{ row }">
            <span class="hours-value">{{ row.totalHours }} h</span>
          </template>
        </el-table-column>
        <el-table-column label="日均工时" width="140" align="center">
          <template #default="{ row }">
            <span>{{ row.checkinDays > 0 ? (row.totalHours / row.checkinDays).toFixed(1) : '0.0' }} h</span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="stats.length === 0 && !loading" class="empty-tip">
        该月份暂无考勤数据
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import request from '../utils/request';

const stats = ref([]);
const loading = ref(true);
const now = new Date();
const selectedMonth = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`);

const loadStats = async () => {
  loading.value = true;
  const [year, month] = selectedMonth.value.split('-');
  try {
    stats.value = await request.get('/admin/attendance/stats', {
      params: { year: parseInt(year), month: parseInt(month) }
    });
  } catch {
    ElMessage.error('获取统计数据失败');
  } finally {
    loading.value = false;
  }
};

onMounted(loadStats);
</script>

<style scoped>
.page-container { padding: 0; }
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 { margin: 0; font-size: 20px; color: #1a1a2e; }
.hours-value { font-weight: 600; color: #409eff; }
.empty-tip { text-align: center; color: #909399; padding: 30px 0; }
</style>
