<template>
  <div class="approval-container">
    <!-- 审批列表卡片 -->
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">请假审批中心</span>
          <el-button 
            type="primary" 
            size="small" 
            @click="fetchPendingLeaves"
            icon="el-icon-refresh"
          >
            刷新列表
          </el-button>
        </div>
      </template>

      <!-- 待审批列表 -->
      <el-table 
        :data="pendingLeaves" 
        border 
        stripe 
        v-loading="loading"
        style="width: 100%; margin-top: 20px"
        empty-text="暂无待审批的请假申请"
      >
        <!-- 基础列 -->
        <el-table-column prop="id" label="申请ID" width="80" align="center" />
        <el-table-column 
          prop="username" 
          label="申请人" 
          width="120" 
          align="center" 
        />
        <el-table-column 
          prop="type" 
          label="请假类型" 
          width="100" 
          align="center"
        >
          <template #default="scope">
            <el-tag 
              :type="scope.row.type === 'PERSONAL' ? 'info' : 
                     scope.row.type === 'SICK' ? 'warning' : 
                     scope.row.type === 'ANNUAL' ? 'primary' : 'default'"
            >
              {{ 
                scope.row.type === 'PERSONAL' ? '事假' : 
                scope.row.type === 'SICK' ? '病假' : 
                scope.row.type === 'ANNUAL' ? '年假' : '其他' 
              }}
            </el-tag>
          </template>
        </el-table-column>
        
        <!-- 时间列 -->
        <el-table-column prop="start" label="开始日期" width="120" align="center" />
        <el-table-column prop="end" label="结束日期" width="120" align="center" />
        <el-table-column 
          label="请假时长" 
          width="100" 
          align="center"
        >
          <template #default="scope">
            {{ calcLeaveDays(scope.row.start, scope.row.end) }} 天
          </template>
        </el-table-column>
        
        <!-- 原因列 -->
        <el-table-column 
          prop="reason" 
          label="请假理由" 
          min-width="200"
          show-overflow-tooltip
        />
        
        <!-- 操作列 -->
        <el-table-column label="操作" width="200" align="center">
          <template #default="scope">
            <el-button 
              type="success" 
              size="small" 
              icon="el-icon-check"
              @click="handleApprove(scope.row.id, true)"
              :disabled="processingId === scope.row.id"
            >
              通过
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              icon="el-icon-close"
              @click="handleApprove(scope.row.id, false)"
              :disabled="processingId === scope.row.id"
            >
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '../utils/request'; // 复用你的请求工具

// 响应式数据
const pendingLeaves = ref([]); // 待审批列表
const loading = ref(false); // 列表加载状态
const processingId = ref(null); // 正在处理的申请ID（防止重复提交）

// 页面加载时获取待审批列表
onMounted(() => {
  fetchPendingLeaves();
});

// 获取待审批列表（对接 /api/leave/pending）
const fetchPendingLeaves = async () => {
  try {
    loading.value = true;
    const res = await request.get('/leave/pending');
    // 后端返回的是List<Leave>，直接赋值
    pendingLeaves.value = res || [];
  } catch (error) {
    ElMessage.error('获取待审批列表失败：' + (error.response?.data?.message || error.message));
  } finally {
    loading.value = false;
  }
};

// 计算请假天数
const calcLeaveDays = (start, end) => {
  if (!start || !end) return 0;
  const startDate = new Date(start);
  const endDate = new Date(end);
  const days = Math.ceil((endDate - startDate) / (1000 * 60 * 60 * 24)) + 1;
  return days > 0 ? days : 1;
};

// 处理审批操作（对接 /api/leave/{id}/approve）
const handleApprove = async (leaveId, pass) => {
  // 标记正在处理，防止重复点击
  processingId.value = leaveId;
  
  try {
    // 弹出备注输入框（拒绝时必填备注）
    const { value: remark } = await ElMessageBox.prompt(
      pass ? '请输入审批通过备注（可选）' : '请输入拒绝原因（必填）',
      pass ? '审批通过' : '拒绝申请',
      {
        inputPlaceholder: pass ? '如：同意请假' : '如：理由不充分，暂不批准',
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        // 拒绝时校验备注不能为空
        inputValidator: (value) => {
          if (!pass && !value.trim()) {
            return '拒绝原因不能为空！';
          }
          return true;
        }
      }
    );

    // 调用审批接口
    await request.put(`/leave/${leaveId}/approve`, null, {
      params: {
        pass: pass, // 是否通过（true/false）
        remark: remark?.trim() || '' // 审批备注
      }
    });

    // 提示成功
    ElMessage.success(pass ? '审批通过成功！' : '已拒绝该请假申请！');
    // 刷新列表
    fetchPendingLeaves();
  } catch (error) {
    // 取消操作不提示错误
    if (error.name !== 'CanceledError') {
      ElMessage.error('审批操作失败：' + (error.response?.data?.message || error.message));
    }
  } finally {
    // 取消处理标记
    processingId.value = null;
  }
};
</script>

<style scoped>
.approval-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

:deep(.el-table) {
  --el-table-header-text-color: #303133;
  --el-table-row-hover-bg-color: #f8f9fa;
}

:deep(.el-tag) {
  --el-tag-padding: 2px 8px;
}
</style>