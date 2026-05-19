<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总库存</div>
          <div class="stat-value">{{ stats.totalInventory }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">已上架</div>
          <div class="stat-value">{{ stats.onShelf }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总订单</div>
          <div class="stat-value">{{ stats.totalOrders }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-title">总销售额</div>
          <div class="stat-value">¥{{ stats.totalSales }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card title="库存状态">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="在库">{{ stats.inStock }}</el-descriptions-item>
            <el-descriptions-item label="已上架">{{ stats.onShelf }}</el-descriptions-item>
            <el-descriptions-item label="已售出">{{ stats.sold }}</el-descriptions-item>
            <el-descriptions-item label="已退货">{{ stats.returned }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="订单状态">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="待发货">{{ stats.pendingShip }}</el-descriptions-item>
            <el-descriptions-item label="已发货">{{ stats.shipped }}</el-descriptions-item>
            <el-descriptions-item label="已完成">{{ stats.completed }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboard } from '../../api/statistics'

const stats = ref({})

const loadData = async () => {
  const res = await getDashboard()
  stats.value = res.data
}

onMounted(loadData)
</script>

<style scoped>
.stat-title {
  color: #909399;
  font-size: 14px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-top: 8px;
}
</style>
