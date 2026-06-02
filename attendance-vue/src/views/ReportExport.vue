<template>
  <div class="page-container">
    <div class="page-header">
      <h2>报表导出</h2>
    </div>

    <el-card class="export-card">
      <el-form label-width="100px" style="max-width: 500px;">
        <el-form-item label="导出范围">
          <el-radio-group v-model="period" @change="onPeriodChange">
            <el-radio-button :value="1">月度</el-radio-button>
            <el-radio-button :value="2">季度</el-radio-button>
            <el-radio-button :value="3">年度</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="选择年份">
          <el-select v-model="year" placeholder="选择年份" style="width: 160px;">
            <el-option v-for="y in yearOptions" :key="y" :label="y + '年'" :value="y" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="period === 1" label="选择月份">
          <el-select v-model="month" placeholder="选择月份" style="width: 160px;">
            <el-option v-for="m in 12" :key="m" :label="m + '月'" :value="m" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="period === 2" label="选择季度">
          <el-select v-model="quarter" placeholder="选择季度" style="width: 160px;">
            <el-option label="第一季度 (1-3月)" :value="1" />
            <el-option label="第二季度 (4-6月)" :value="4" />
            <el-option label="第三季度 (7-9月)" :value="7" />
            <el-option label="第四季度 (10-12月)" :value="10" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleExport" :loading="exporting" size="large">
            <el-icon><Download /></el-icon>
            导出 Excel
          </el-button>
        </el-form-item>
      </el-form>

      <div class="export-desc">
        <p><strong>导出说明：</strong></p>
        <ul>
          <li>月度：导出指定月份所有员工的每日打卡明细 + 汇总</li>
          <li>季度：导出指定季度所有员工的考勤数据</li>
          <li>年度：导出整年所有员工的考勤数据</li>
          <li>Excel 包含每个员工的独立 sheet 和汇总 sheet</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { Download } from '@element-plus/icons-vue';
import request from '../utils/request';

const now = new Date();
const period = ref(1);
const year = ref(now.getFullYear());
const month = ref(now.getMonth() + 1);
const quarter = ref(1);
const exporting = ref(false);

const currentYear = now.getFullYear();
const yearOptions = [currentYear, currentYear - 1, currentYear - 2];

const onPeriodChange = () => {};

const handleExport = async () => {
  exporting.value = true;
  try {
    const params = { year: year.value, period: period.value };
    if (period.value === 1) params.month = month.value;
    if (period.value === 2) params.month = quarter.value;

    const res = await request.get('/admin/attendance/export', {
      params,
      responseType: 'blob'
    });

    const periodLabel = period.value === 1 ? `${month.value}月`
      : period.value === 2 ? `Q${(quarter.value - 1) / 3 + 1}`
      : '全年';

    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `考勤报表_${year.value}年${periodLabel}.xlsx`;
    a.click();
    window.URL.revokeObjectURL(url);
    ElMessage.success('导出成功');
  } catch {
    ElMessage.error('导出失败');
  } finally {
    exporting.value = false;
  }
};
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
.export-card { max-width: 700px; }
.export-desc {
  margin-top: 24px;
  padding: 16px;
  background: #f8f9fb;
  border-radius: 8px;
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}
.export-desc p { margin: 0 0 8px; color: #333; }
.export-desc ul { margin: 0; padding-left: 20px; }
</style>
