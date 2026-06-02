<template>
  <div class="leave-container">
    <!-- 请假申请表单 -->
    <el-card class="apply-card">
      <template #header>
        <span>请假申请</span>
      </template>
      <el-form
        ref="leaveFormRef"
        :model="leaveForm"
        :rules="leaveRules"
        label-width="100px"
        style="max-width: 600px; margin: 0 auto"
      >
        <el-form-item label="请假类型" prop="type">
          <el-select v-model="leaveForm.type" placeholder="请选择请假类型">
            <el-option label="事假" value="PERSONAL" />
            <el-option label="病假" value="SICK" />
            <el-option label="年假" value="ANNUAL" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>

        <el-form-item label="开始日期" prop="start">
          <el-date-picker
            v-model="leaveForm.start"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledPastDate"
            placeholder="选择开始日期"
          />
        </el-form-item>

        <el-form-item label="结束日期" prop="end">
          <el-date-picker
            v-model="leaveForm.end"
            type="date"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled="!leaveForm.start"
            :disabled-date="(time) => disabledEndDate(time, leaveForm.start)" 
            placeholder="选择结束日期"
          />
        </el-form-item>

        <el-form-item label="请假理由" prop="reason">
          <el-input
            v-model="leaveForm.reason"
            type="textarea"
            rows="4"
            placeholder="请输入请假理由"
          />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="leaveForm.remark"
            type="textarea"
            rows="2"
            placeholder="可选备注信息"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitLeave" :loading="submitting">提交申请</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 我的请假记录 -->
    <el-card class="record-card" style="margin-top: 20px">
      <template #header>
        <span>我的请假记录</span>
      </template>
      <el-table :data="leaveRecords" border stripe style="width: 100%">
        <el-table-column prop="id" label="申请ID" width="80" />
        <el-table-column prop="type" label="请假类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.type === 'PERSONAL'">事假</el-tag>
            <el-tag v-else-if="scope.row.type === 'SICK'" type="warning">病假</el-tag>
            <el-tag v-else-if="scope.row.type === 'ANNUAL'" type="primary">年假</el-tag>
            <el-tag v-else type="info">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="start" label="开始日期" width="120" />  <!-- 修正字段 startDate -> start -->
        <el-table-column prop="end" label="结束日期" width="120" />    <!-- 修正字段 endDate -> end -->
        <el-table-column prop="status" label="审批状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 'PENDING'" type="info">待审批</el-tag>
            <el-tag v-else-if="scope.row.status === 'APPROVED'" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="请假理由" min-width="200" />
        <el-table-column prop="approveRemark" label="审批备注" min-width="150">
          <template #default="scope">
            {{ scope.row.approveRemark || '-' }}
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="leaveRecords.length > 0"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="leaveRecords.length"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '../utils/request';

// 响应式数据
const leaveFormRef = ref(null);
// 修正表单字段名：startDate/endDate -> start/end（匹配后端DTO）
const leaveForm = ref({
  type: '',
  start: '',
  end: '',
  reason: '',
  remark: ''
});
const leaveRecords = ref([]);
const submitting = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);

// 表单校验规则（修正prop名，与表单字段一致）
const leaveRules = ref({
  type: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  start: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  end: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假理由', trigger: 'blur' }]
});

// 禁止选择过去的日期（优化：允许选择当天）
const disabledPastDate = (time) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return time.getTime() < today.getTime();
};

// 结束日期不能早于开始日期
const disabledEndDate = (time, startDate) => {
  if (!startDate) return true;
  const start = new Date(startDate).getTime();
  // 结束日期不能小于开始日期
  return time.getTime() < start;
};

// 提交请假申请
const submitLeave = async () => {
  if (!leaveFormRef.value) return;
  
  try {
    await leaveFormRef.value.validate();
    submitting.value = true;

    // 调用后端请假接口（提交的字段与后端DTO一致）
    const res = await request.post('/leave', leaveForm.value);
    ElMessage.success('请假申请提交成功，等待审批');
    
    // 重置表单并刷新记录
    resetForm();
    getLeaveRecords();
  } catch (error) {
    if (error.name !== 'ValidationError') {
      ElMessage.error('提交失败：' + (error.response?.data?.message || error.message));
    }
  } finally {
    submitting.value = false;
  }
};

// 重置表单（修正重置字段，与表单一致）
const resetForm = () => {
  if (leaveFormRef.value) {
    leaveFormRef.value.resetFields();
  }
  leaveForm.value = {
    type: '',
    start: '',
    end: '',
    reason: '',
    remark: ''
  };
};

// 获取我的请假记录
const getLeaveRecords = async () => {
  try {
    const res = await request.get('/leave');
    leaveRecords.value = res;
  } catch (error) {
    ElMessage.error('获取请假记录失败：' + (error.response?.data?.message || error.message));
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
  getLeaveRecords();
});
</script>

<style scoped>
.leave-container {
  padding: 20px;
}
.apply-card {
  max-width: 800px;
  margin: 0 auto 20px;
}
.record-card {
  max-width: 1200px;
  margin: 0 auto;
}
:deep(.el-form-item) {
  margin-bottom: 20px;
}
</style>