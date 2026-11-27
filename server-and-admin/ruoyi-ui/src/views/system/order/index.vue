<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="订单号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          placeholder="请输入订单号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="类型" prop="recordType">
        <el-select
          v-model="queryParams.recordType"
          placeholder="请选择类型"
          clearable
          style="width: 180px"
          @change="handleQuery"
        >
          <el-option label="兑换" value="exchange" />
          <el-option label="慰问" value="care" />
        </el-select>
      </el-form-item>

      <el-form-item label="慰问对象" prop="receiverName">
        <el-input
          v-model="queryParams.receiverName"
          placeholder="请输入慰问对象"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="志愿者" prop="distributorName">
        <el-input
          v-model="queryParams.distributorName"
          placeholder="请输入志愿者"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="慰问物资" prop="receivedItems">
        <el-input
          v-model="queryParams.receivedItems"
          placeholder="请输入慰问物资"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="慰问时间" prop="receiveTime">
        <el-date-picker
          clearable
          v-model="queryParams.receiveTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择慰问时间"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:order:add']"
        >新增</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:order:edit']"
        >修改</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:order:remove']"
        >删除</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:order:export']"
        >导出</el-button>
      </el-col>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />

      <el-table-column label="订单号" align="center" prop="orderNo" width="160" />

      <el-table-column label="类型" align="center" width="90">
        <template slot-scope="scope">
          <el-tag v-if="isExchangeOrder(scope.row)" type="primary">兑换</el-tag>
          <el-tag v-else type="warning">慰问</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="对象" align="center" prop="receiverName" width="120" />

      <el-table-column label="分发人" align="center" prop="distributorName" width="120" />

      <el-table-column label="物资" align="center" prop="receivedItems" width="180" />

      <el-table-column label="生成时间" align="center" prop="createTime" width="160">
        <template slot-scope="scope">
          <span>{{ scope.row.createTime ? parseTime(scope.row.createTime, '{y}-{m}-{d}') : '-' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="兑换/慰问时间" align="center" prop="receiveTime" width="160">
        <template slot-scope="scope">
          <span>{{ scope.row.receiveTime ? parseTime(scope.row.receiveTime, '{y}-{m}-{d}') : '未填写' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="地点" align="center" prop="receiveLocation" width="140">
        <template slot-scope="scope">
          <span>{{ scope.row.receiveLocation || '未填写' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="订单状态" align="center" prop="orderStatus" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.orderStatus === '0'" type="warning">待领取</el-tag>
          <el-tag v-else-if="scope.row.orderStatus === '1'" type="success">已领取</el-tag>
          <el-tag v-else-if="scope.row.orderStatus === '2'" type="info">已取消</el-tag>
          <el-tag v-else>未知</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="备注" align="center" prop="remark" width="180" />

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:order:edit']"
          >修改</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:order:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改慰问订单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="订单号" prop="orderNo">
              <el-input
                v-model="form.orderNo"
                placeholder="系统自动生成"
                disabled
              />
              <div class="form-tip">后台新增慰问订单时，订单号由系统自动生成</div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="慰问对象" prop="userId">
              <el-select
                v-model="form.userId"
                placeholder="请选择慰问对象"
                filterable
                clearable
                style="width: 100%"
                @change="handleReceiverChange"
              >
                <el-option
                  v-for="user in userOptions"
                  :key="user.userId"
                  :label="(user.nickName || user.userName) + '（ID：' + user.userId + '）'"
                  :value="user.userId"
                />
              </el-select>
              <div class="form-tip">选择慰问对象后，会自动保存该用户ID，用户端才能看到这条慰问订单</div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="志愿者" prop="distributorName">
              <el-input v-model="form.distributorName" placeholder="请输入志愿者姓名" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="慰问物资" prop="receivedItems">
              <el-select
                v-model="form.receivedItems"
                placeholder="请选择慰问物资"
                filterable
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="item in careItemOptions"
                  :key="item.itemId"
                  :label="formatCareItemLabel(item)"
                  :value="item.itemName"
                />
              </el-select>
              <div class="form-tip">这里只显示物品管理中“物资类别”为“慰问专用”的物品</div>
            </el-form-item>
          </el-col>

          <el-col :span="24" v-if="form.createTime">
            <el-form-item label="生成时间" prop="createTime">
              <el-input
                :value="parseTime(form.createTime, '{y}-{m}-{d}')"
                disabled
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="慰问时间" prop="receiveTime">
              <el-date-picker
                clearable
                v-model="form.receiveTime"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择慰问时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="慰问地点" prop="receiveLocation">
              <el-input v-model="form.receiveLocation" placeholder="请输入慰问地点" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="慰问照片" prop="receivePhoto">
              <image-upload v-model="form.receivePhoto" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="订单状态" prop="orderStatus">
              <el-select v-model="form.orderStatus" placeholder="请选择订单状态" clearable style="width: 100%">
                <el-option label="待领取" value="0" />
                <el-option label="已领取" value="1" />
                <el-option label="已取消" value="2" />
              </el-select>
              <div class="form-tip">后台新增慰问订单默认状态为“已领取”</div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listOrder, getOrder, delOrder, addOrder, updateOrder } from "@/api/system/order"
import { listUser } from "@/api/system/user"
import { listItem } from "@/api/system/item"

export default {
  name: "Order",
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      orderList: [],
      title: "",
      open: false,
      userOptions: [],
      careItemOptions: [],

      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderNo: null,
        recordType: null,
        receiverName: null,
        distributorName: null,
        receivedItems: null,
        receiveTime: null,
        receiveLocation: null,
        orderStatus: null
      },

      form: {},

      rules: {
        userId: [
          { required: true, message: "慰问对象不能为空", trigger: "change" }
        ],
        distributorName: [
          { required: true, message: "志愿者不能为空", trigger: "blur" }
        ],
        receivedItems: [
          { required: true, message: "慰问物资不能为空", trigger: "change" }
        ],
        receiveTime: [
          { required: true, message: "慰问时间不能为空", trigger: "change" }
        ]
      }
    }
  },

  created() {
    this.getList()
    this.getUserOptions()
    this.getCareItemOptions()
  },

  methods: {
    /** 查询订单管理列表 */
    getList() {
      this.loading = true

      const params = Object.assign({}, this.queryParams)
      const recordType = params.recordType

      delete params.recordType

      if (recordType) {
        params.pageNum = 1
        params.pageSize = 9999
      }

      listOrder(params).then(response => {
        let rows = response.rows || []

        if (recordType === "exchange") {
          rows = rows.filter(item => this.isExchangeOrder(item))
        }

        if (recordType === "care") {
          rows = rows.filter(item => this.isCareOrder(item))
        }

        if (recordType) {
          const start = (this.queryParams.pageNum - 1) * this.queryParams.pageSize
          const end = start + this.queryParams.pageSize

          this.total = rows.length
          this.orderList = rows.slice(start, end)
        } else {
          this.orderList = rows
          this.total = response.total
        }

        this.loading = false
      }).catch(() => {
        this.orderList = []
        this.total = 0
        this.loading = false
      })
    },

    cancel() {
      this.open = false
      this.reset()
    },

    reset() {
      this.form = {
        orderId: null,
        orderNo: null,
        userId: null,
        receiverName: null,
        distributorName: null,
        receivedItems: null,
        receiveTime: this.getToday(),
        receiveLocation: null,
        receivePhoto: null,
        orderStatus: "1",
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null
      }
      this.resetForm("form")
    },

    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },

    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },

    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.orderId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },

    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加慰问订单"
      this.getCareItemOptions()
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.clearValidate()
        }
      })
    },

    handleUpdate(row) {
      this.reset()
      const orderId = row.orderId || this.ids
      getOrder(orderId).then(response => {
        this.form = response.data || {}

        if (this.form.userId != null) {
          this.form.userId = Number(this.form.userId)
        }

        if (this.form.orderStatus == null || this.form.orderStatus === "") {
          this.form.orderStatus = "1"
        }

        this.open = true
        this.title = "修改订单管理"

        this.$nextTick(() => {
          if (this.$refs.form) {
            this.$refs.form.clearValidate()
          }
        })
      })
    },

    handleReceiverChange(userId) {
      const user = this.userOptions.find(item => String(item.userId) === String(userId))

      if (user) {
        this.form.receiverName = user.nickName || user.userName
      } else {
        this.form.receiverName = null
      }
    },

    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          const submitData = Object.assign({}, this.form)

          if (submitData.userId) {
            const user = this.userOptions.find(item => String(item.userId) === String(submitData.userId))
            if (user) {
              submitData.receiverName = user.nickName || user.userName
            }
          }

          // 后台新增慰问订单：订单号交给后端自动生成
          if (submitData.orderId == null) {
            submitData.orderNo = null
            submitData.orderStatus = submitData.orderStatus || "1"
          }

          if (submitData.orderId != null) {
            updateOrder(submitData).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addOrder(submitData).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },

    handleDelete(row) {
      const orderIds = row.orderId || this.ids
      this.$modal.confirm('是否确认删除订单管理编号为"' + orderIds + '"的数据项？').then(function() {
        return delOrder(orderIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },

    handleExport() {
      const params = Object.assign({}, this.queryParams)
      delete params.recordType

      this.download('system/order/export', {
        ...params
      }, `order_${new Date().getTime()}.xlsx`)
    },

    getUserOptions() {
      listUser({
        pageNum: 1,
        pageSize: 1000
      }).then(response => {
        this.userOptions = response.rows || []
      }).catch(() => {
        this.userOptions = []
      })
    },

    getCareItemOptions() {
      listItem({
        pageNum: 1,
        pageSize: 1000,
        status: "1",
        specialForCare: "1"
      }).then(response => {
        this.careItemOptions = response.rows || []
      }).catch(() => {
        this.careItemOptions = []
      })
    },

    formatCareItemLabel(item) {
      if (!item) {
        return ""
      }

      const stock = item.stock == null ? 0 : item.stock
      const communityName = item.communityName || "全部社区"

      return item.itemName + "（库存：" + stock + "，" + communityName + "）"
    },

    getToday() {
      const date = new Date()
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, "0")
      const d = String(date.getDate()).padStart(2, "0")

      return y + "-" + m + "-" + d
    },

    isExchangeOrder(row) {
      if (!row) {
        return false
      }

      const orderNo = row.orderNo || ""
      const distributorName = row.distributorName || ""

      return orderNo.indexOf("EX") === 0 || distributorName === "线上兑换"
    },

    isCareOrder(row) {
      if (!row) {
        return false
      }

      return !this.isExchangeOrder(row)
    }
  }
}
</script>

<style scoped>
.form-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}
</style>
