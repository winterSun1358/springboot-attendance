<template>
  <div class="page-container">
    <div class="page-header">
      <h2>员工管理</h2>
    </div>

    <el-card>
      <el-table :data="employees" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="username" label="员工姓名" min-width="150" />
        <el-table-column label="角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ row.role === 'ADMIN' ? '管理员' : '员工' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="showCheckins(row)">
              查看考勤
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 员工考勤弹窗 -->
    <el-dialog v-model="dialogVisible" :title="currentEmployee + ' 的考勤记录'" width="800px" destroy-on-close>
      <div class="dialog-toolbar">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          @change="loadCheckins"
        />
      </div>
      <el-table :data="checkinList" stripe v-loading="checkinLoading" style="width: 100%; margin-top: 12px;">
        <el-table-column prop="checkDate" label="日期" width="130" align="center" />
        <el-table-column label="上班打卡" width="180" align="center">
          <template #default="{ row }">
            <span v-if="row.type === 'WORK_IN'">{{ formatTime(row.checkTime) }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="下班打卡" width="180" align="center">
          <template #default="{ row }">
            <span v-if="row.type === 'WORK_OUT'">{{ formatTime(row.checkTime) }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 'WORK_IN' ? 'primary' : 'success'" size="small">
              {{ row.type === 'WORK_IN' ? '上班' : '下班' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="checkinList.length === 0 && !checkinLoading" class="empty-tip">
        该时间段无打卡记录
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import request from '../utils/request';

const employees = ref([]);
const loading = ref(true);
const dialogVisible = ref(false);
const currentEmployee = ref('');
const currentEmployeeId = ref(null);
const checkinList = ref([]);
const checkinLoading = ref(false);
const dateRange = ref([]);

const loadEmployees = async () => {
  loading.value = true;
  try {
    employees.value = await request.get('/admin/employees');
  } catch {
    ElMessage.error('获取员工列表失败');
  } finally {
    loading.value = false;
  }
};

const showCheckins = (row) => {
  currentEmployee.value = row.username;
  currentEmployeeId.value = row.id;
  const end = new Date();
  const start = new Date();
  start.setMonth(start.getMonth() - 1);
  dateRange.value = [start.toISOString().split('T')[0], end.toISOString().split('T')[0]];
  dialogVisible.value = true;
  loadCheckins();
};

const loadCheckins = async () => {
  if (!dateRange.value || dateRange.value.length < 2) return;
  checkinLoading.value = true;
  try {
    checkinList.value = await request.get(`/admin/employees/${currentEmployeeId.value}/checkins`, {
      params: { start: dateRange.value[0], end: dateRange.value[1] }
    });
  } catch {
    ElMessage.error('获取考勤记录失败');
  } finally {
    checkinLoading.value = false;
  }
};

const formatTime = (t) => {
  if (!t) return '-';
  const d = new Date(t);
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
};

onMounted(loadEmployees);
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
.dialog-toolbar { margin-bottom: 8px; }
.text-muted { color: #c0c4cc; }
.empty-tip { text-align: center; color: #909399; padding: 30px 0; }
</style>
