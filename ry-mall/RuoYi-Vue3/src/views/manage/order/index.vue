<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="60px" label-position="right">
      <el-form-item label="订单编号" prop="orderSn">
        <el-input
          v-model="queryParams.orderSn"
          placeholder="订单编号"
          clearable
          @keyup.enter="handleQuery"
          style="width: 150px;"
        />
      </el-form-item>
      <el-form-item label="会员账号" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="会员账号"
          clearable
          @keyup.enter="handleQuery"
          style="width: 150px;"
        />
      </el-form-item>
      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="订单状态" clearable style="width: 120px;">
          <el-option
            v-for="dict in order_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="收货人姓名" prop="receiverName">
        <el-input
          v-model="queryParams.receiverName"
          placeholder="收货人姓名"
          clearable
          @keyup.enter="handleQuery"
          style="width: 120px;"
        />
      </el-form-item>
      <el-form-item label="收货人电话" prop="receiverPhone">
        <el-input
          v-model="queryParams.receiverPhone"
          placeholder="收货人电话"
          clearable
          @keyup.enter="handleQuery"
          style="width: 120px;"
        />
      </el-form-item>
      <el-form-item label="提交时间">
        <el-date-picker
          v-model="daterangeCreateTime"
          value-format="YYYY-MM-DD"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['manage:order:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['manage:order:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['manage:order:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['manage:order:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      
      <el-table-column label="订单编号" align="center" width="180">
        <template #default="scope">
          <el-tooltip class="item" effect="dark" :content="scope.row.orderSn" placement="top">
            <span style="cursor: pointer; color: #409EFF;">
              {{ scope.row.orderSn.substring(0, 8) }}...
              <i class="el-icon-copy-document" @click.stop="handleCopy(scope.row.orderSn)"></i>
            </span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="会员账号" align="center" prop="userName" width="120" />
      <el-table-column label="订单金额" align="center" prop="totalAmount" width="120">
        <template #default="scope">
          <span style="color: #F56C6C; font-weight: bold;">¥ {{ scope.row.totalAmount }}</span>
        </template>
      </el-table-column>
      <!-- <el-table-column label="应付金额" align="center" prop="payAmount" width="120">
        <template #default="scope">
          <span style="color: #F56C6C; font-weight: bold;">¥ {{ scope.row.payAmount }}</span>
        </template>
      </el-table-column> -->
      <el-table-column label="收货人" align="center" prop="receiverName" width="100" />
      <el-table-column label="电话" align="center" prop="receiverPhone" width="120" />
      <el-table-column label="支付时间" align="center" prop="paymentTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.paymentTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发货时间" align="center" prop="deliveryTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.deliveryTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" align="center" prop="createTime" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="danger">待付款</el-tag>
          <el-tag v-else-if="scope.row.status === 1" type="warning">待发货</el-tag>
          <el-tag v-else-if="scope.row.status === 2" type="primary">已发货</el-tag>
          <el-tag v-else-if="scope.row.status === 3" type="success">已完成</el-tag>
          <el-tag v-else type="info">已关闭</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right" width="140" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">详情</el-button>
          <el-button size="mini" type="text" icon="el-icon-truck" v-if="scope.row.status === 1" @click="handleDelivery(scope.row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改订单信息对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="orderRef" :model="form" :rules="rules" label-width="80px">
        <el-divider content-position="center">订单详情信息</el-divider>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" icon="Plus" @click="handleAddOmsOrderItem">添加</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" icon="Delete" @click="handleDeleteOmsOrderItem">删除</el-button>
          </el-col>
        </el-row>
        <el-table :data="omsOrderItemList" :row-class-name="rowOmsOrderItemIndex" @selection-change="handleOmsOrderItemSelectionChange" ref="omsOrderItem">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column label="序号" align="center" prop="index" width="50"/>
          <el-table-column label="商品名称" prop="productName" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.productName" placeholder="请输入商品名称" />
            </template>
          </el-table-column>
          <el-table-column label="销售价格" prop="productPrice" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.productPrice" placeholder="请输入销售价格" />
            </template>
          </el-table-column>
          <el-table-column label="购买数量" prop="productQuantity" width="150">
            <template #default="scope">
              <el-input v-model="scope.row.productQuantity" placeholder="请输入购买数量" />
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 订单详情侧边抽屉 -->
    <el-drawer
      title="订单详情"
      v-model="openDetail"
      direction="rtl"
      size="50%"
    >
      <div style="padding: 20px;">
        <el-descriptions title="基本信息" :column="2" border>
          <el-descriptions-item label="订单编号">{{ form.orderSn }}</el-descriptions-item>
          <el-descriptions-item label="用户账号">{{ form.userName }}</el-descriptions-item>
          <el-descriptions-item label="支付金额">¥ {{ form.payAmount }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag v-if="form.status === 0" type="danger">待付款</el-tag>
            <el-tag v-else-if="form.status === 1" type="warning">待发货</el-tag>
            <el-tag v-else-if="form.status === 2" type="primary">已发货</el-tag>
            <el-tag v-else-if="form.status === 3" type="success">已完成</el-tag>
            <el-tag v-else type="info">已关闭</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="收货人">{{ form.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ form.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ form.receiverDetailAddress }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ parseTime(form.paymentTime, '{y}-{m}-{d}') }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ parseTime(form.deliveryTime, '{y}-{m}-{d}') }}</el-descriptions-item>
        </el-descriptions>

        <el-divider></el-divider>

        <h3>商品清单</h3>
        <el-table :data="form.omsOrderItemList" border>
          <el-table-column label="商品图片" width="100">
            <template #default="scope">
              <el-image :src="scope.row.productPic" style="width: 50px; height: 50px" fit="contain"/>
            </template>
          </el-table-column>
          <el-table-column label="商品名称" prop="productName"></el-table-column>
          <el-table-column label="价格">
            <template #default="scope">¥ {{ scope.row.productPrice }}</template>
          </el-table-column>
          <el-table-column label="数量" prop="productQuantity" width="80"></el-table-column>
          <el-table-column label="小计">
            <template #default="scope">
              ¥ {{ (scope.row.productPrice * scope.row.productQuantity).toFixed(2) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup name="Order">
import { listOrder, getOrder, delOrder, addOrder, updateOrder } from "@/api/manage/order"

const { proxy } = getCurrentInstance()
const { order_status } = proxy.useDict('order_status')

const orderList = ref([])
const omsOrderItemList = ref([])
const open = ref(false)
const openDetail = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const checkedOmsOrderItem = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")
const daterangeCreateTime = ref([])

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderSn: null,
    userId: null,
    userName: null,
    status: null,
    receiverName: null,
    receiverPhone: null,
    createTime: null
  },
  rules: {
    userId: [
      { required: true, message: "用户ID不能为空", trigger: "blur" }
    ],
    receiverName: [
      { required: true, message: "收货人姓名不能为空", trigger: "blur" }
    ],
    receiverPhone: [
      { required: true, message: "收货人电话不能为空", trigger: "blur" }
    ],
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询订单信息列表 */
function getList() {
  loading.value = true
  queryParams.value.params = {}
  if (null != daterangeCreateTime.value && '' != daterangeCreateTime.value) {
    queryParams.value.params["beginCreateTime"] = daterangeCreateTime.value[0]
    queryParams.value.params["endCreateTime"] = daterangeCreateTime.value[1]
  }
  listOrder(queryParams.value).then(response => {
    orderList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 取消按钮
function cancel() {
  open.value = false
  reset()
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    orderSn: null,
    userId: null,
    totalAmount: null,
    payAmount: null,
    status: null,
    receiverName: null,
    receiverPhone: null,
    receiverDetailAddress: null,
    note: null,
    paymentTime: null,
    deliveryTime: null,
    receiveTime: null,
    createTime: null
  }
  omsOrderItemList.value = []
  proxy.resetForm("orderRef")
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  daterangeCreateTime.value = []
  proxy.resetForm("queryRef")
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加订单信息"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getOrder(_id).then(response => {
    form.value = response.data
    omsOrderItemList.value = response.data.omsOrderItemList
    open.value = true
    title.value = "修改订单信息"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["orderRef"].validate(valid => {
    if (valid) {
      form.value.omsOrderItemList = omsOrderItemList.value
      if (form.value.id != null) {
        updateOrder(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addOrder(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value
  proxy.$modal.confirm('是否确认删除订单信息编号为"' + _ids + '"的数据项？').then(function() {
    return delOrder(_ids)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 订单详情序号 */
function rowOmsOrderItemIndex({ row, rowIndex }) {
  row.index = rowIndex + 1
}

/** 订单详情添加按钮操作 */
function handleAddOmsOrderItem() {
  let obj = {}
  obj.productPic = ""
  obj.productName = ""
  obj.productPrice = ""
  obj.productQuantity = ""
  omsOrderItemList.value.push(obj)
}

/** 订单详情删除按钮操作 */
function handleDeleteOmsOrderItem() {
  if (checkedOmsOrderItem.value.length == 0) {
    proxy.$modal.msgError("请先选择要删除的订单详情数据")
  } else {
    const omsOrderItems = omsOrderItemList.value
    const checkedOmsOrderItems = checkedOmsOrderItem.value
    omsOrderItemList.value = omsOrderItems.filter(function(item) {
      return checkedOmsOrderItems.indexOf(item.index) == -1
    })
  }
}

/** 复选框选中数据 */
function handleOmsOrderItemSelectionChange(selection) {
  checkedOmsOrderItem.value = selection.map(item => item.index)
}

/** 详情按钮操作 */
function handleDetail(row) {
  getOrder(row.id).then(response => {
    form.value = response.data
    openDetail.value = true
  })
}

/** 发货按钮操作 */
function handleDelivery(row) {
  proxy.$modal.confirm('是否确认发货订单编号为"' + row.orderSn + '"的数据项？').then(function() {
    return updateOrder({ id: row.id, status: 2, deliveryTime: new Date() })
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("发货成功")
  }).catch(() => {})
}

/** 订单状态格式化 */
function statusFormat(order) {
  if (order.status === 0) return '待付款'
  if (order.status === 1) return '待发货'
  if (order.status === 2) return '已发货'
  if (order.status === 3) return '已完成'
  return '已关闭'
}

/** 复制订单编号 */
function handleCopy(orderSn) {
  navigator.clipboard.writeText(orderSn).then(() => {
    proxy.$modal.msgSuccess('复制成功')
  }).catch(() => {
    proxy.$modal.msgError('复制失败')
  })
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('manage/order/export', {
    ...queryParams.value
  }, `order_${new Date().getTime()}.xlsx`)
}

getList()
</script>
