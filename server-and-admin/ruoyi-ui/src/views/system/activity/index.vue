<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="活动标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入活动标题"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="活动时间" prop="activityTime">
        <el-date-picker
          clearable
          v-model="queryParams.activityTime"
          type="datetime"
          value-format="yyyy-MM-dd HH:mm:ss"
          placeholder="请选择活动时间"
        />
      </el-form-item>

      <el-form-item label="活动地点" prop="location">
        <el-input
          v-model="queryParams.location"
          placeholder="请输入活动地点"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="活动分类" prop="category">
        <el-select
          v-model="queryParams.category"
          placeholder="请选择活动分类"
          clearable
          style="width: 180px"
        >
          <el-option label="理发" value="理发" />
          <el-option label="作业辅导" value="作业辅导" />
          <el-option label="缝补" value="缝补" />
          <el-option label="教育培训" value="教育培训" />
          <el-option label="其他" value="其他" />
        </el-select>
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
          v-hasPermi="['system:activity:add']"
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
          v-hasPermi="['system:activity:edit']"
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
          v-hasPermi="['system:activity:remove']"
        >删除</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:activity:export']"
        >导出</el-button>
      </el-col>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="activityList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />

      <el-table-column label="活动ID" align="center" prop="activityId" width="80" />

      <el-table-column label="活动标题" align="center" prop="title" width="140" />

      <el-table-column label="活动分类" align="center" prop="category" width="120">
        <template slot-scope="scope">
          <el-tag type="primary">
            {{ scope.row.category || '其他' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="活动地点" align="center" prop="location" width="120" />

      <el-table-column label="活动时间" align="center" prop="activityTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.activityTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>

      <el-table-column label="报名截止时间" align="center" prop="deadline" width="160">
        <template slot-scope="scope">
          <span>{{ scope.row.deadline ? parseTime(scope.row.deadline, '{y}-{m}-{d} {h}:{i}') : '未设置' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="最低报名人数" align="center" prop="minCount" width="120" />

      <el-table-column label="人数上限" align="center" prop="limitCount" width="100" />

      <el-table-column label="当前报名人数" align="center" prop="currentCount" width="120">
        <template slot-scope="scope">
          <el-link
            type="primary"
            :underline="false"
            @click="handleViewSignup(scope.row)"
          >
            {{ scope.row.currentCount }}
          </el-link>
        </template>
      </el-table-column>

      <el-table-column label="活动状态" align="center" width="170">
        <template slot-scope="scope">
          <el-tag :type="getActivityStatusType(scope.row)">
            {{ getActivityStatusText(scope.row) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="备注" align="center" prop="remark" width="120" />

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:activity:edit']"
          >修改</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:activity:remove']"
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

    <!-- 添加或修改社区活动对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="900px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="活动标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入活动标题" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="活动分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择活动分类" style="width: 100%;">
                <el-option label="理发" value="理发" />
                <el-option label="作业辅导" value="作业辅导" />
                <el-option label="缝补" value="缝补" />
                <el-option label="教育培训" value="教育培训" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="活动内容" prop="content">
              <editor v-model="form.content" :min-height="192" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="form.location" placeholder="请输入活动地点" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="社区联系人" prop="communityContact">
              <el-input v-model="form.communityContact" placeholder="请输入社区联系人" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="联系人电话" prop="communityContactPhone">
              <el-input v-model="form.communityContactPhone" placeholder="请输入社区联系人电话" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="活动提供方" prop="providerName">
              <el-input v-model="form.providerName" placeholder="请输入活动提供方" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="提供方电话" prop="providerPhone">
              <el-input v-model="form.providerPhone" placeholder="请输入活动提供方电话" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="活动时间" prop="activityTime">
              <el-date-picker
                clearable
                v-model="form.activityTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="请选择活动时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="报名截止" prop="deadline">
              <el-date-picker
                clearable
                v-model="form.deadline"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="请选择报名截止时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="最低报名人数" prop="minCount">
              <el-input-number
                v-model="form.minCount"
                :min="0"
                :precision="0"
                placeholder="请输入最低报名人数"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="人数上限" prop="limitCount">
              <el-input-number
                v-model="form.limitCount"
                :min="1"
                :precision="0"
                placeholder="请输入人数上限"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="当前报名人数" prop="currentCount">
              <el-input-number
                v-model="form.currentCount"
                :min="0"
                :precision="0"
                placeholder="请输入当前报名人数"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="form.remark"
                type="textarea"
                placeholder="请输入内容"
                :rows="3"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 报名人员弹窗 -->
    <el-dialog
      title="报名人员"
      :visible.sync="signupOpen"
      width="700px"
      append-to-body
    >
      <div style="margin-bottom: 12px;">
        活动：{{ signupActivityTitle }}
      </div>

      <el-table
        v-loading="signupLoading"
        :data="signupList"
        border
      >
        <el-table-column label="报名ID" align="center" prop="signupId" width="90" />
        <el-table-column label="用户ID" align="center" prop="userId" width="90" />
        <el-table-column label="报名人姓名" align="center" prop="userName" />
        <el-table-column label="手机号" align="center" prop="phone" />
        <el-table-column label="报名时间" align="center" prop="signupTime" width="160" />

        <el-table-column label="状态" align="center" prop="status" width="90">
          <template slot-scope="scope">
            <el-tag v-if="String(scope.row.status) === '0'" type="success">正常</el-tag>
            <el-tag v-else-if="String(scope.row.status) === '1'" type="info">取消</el-tag>
            <el-tag v-else>未知</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div slot="footer" class="dialog-footer">
        <el-button @click="signupOpen = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listActivity, getActivity, delActivity, addActivity, updateActivity } from "@/api/system/activity"
import { listSignup } from "@/api/system/signup"

export default {
  name: "Activity",
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      activityList: [],
      title: "",
      open: false,

      signupOpen: false,
      signupLoading: false,
      signupList: [],
      signupActivityTitle: "",

      queryParams: {
        pageNum: 1,
        pageSize: 10,
        title: null,
        activityTime: null,
        status: null,
        location: null,
        category: null
      },

      form: {},

      rules: {
        title: [
          { required: true, message: "活动标题不能为空", trigger: "blur" }
        ],
        category: [
          { required: true, message: "活动分类不能为空", trigger: "change" }
        ],
        location: [
          { required: true, message: "活动地点不能为空", trigger: "blur" }
        ],
        activityTime: [
          { required: true, message: "活动时间不能为空", trigger: "change" }
        ],
        deadline: [
          { required: true, message: "报名截止时间不能为空", trigger: "change" }
        ],
        minCount: [
          { required: true, message: "最低报名人数不能为空", trigger: "change" },
          { type: "number", min: 0, message: "最低报名人数不能小于0", trigger: "change" }
        ],
        limitCount: [
          { required: true, message: "人数上限不能为空", trigger: "change" },
          { type: "number", min: 1, message: "人数上限必须大于0", trigger: "change" }
        ]
      }
    }
  },

  created() {
    this.getList()
  },

  methods: {
    /** 查询社区活动列表 */
    getList() {
      this.loading = true
      listActivity(this.queryParams).then(response => {
        this.activityList = response.rows || []
        this.total = response.total
        this.loading = false
      })
    },

    /** 查看报名人员 */
    handleViewSignup(row) {
      this.signupOpen = true
      this.signupActivityTitle = row.title
      this.signupLoading = true
      this.signupList = []

      listSignup({
        activityId: row.activityId,
        pageNum: 1,
        pageSize: 100
      }).then(response => {
        this.signupList = response.rows || []
      }).catch(() => {
        this.$modal.msgError("查询报名人员失败")
      }).finally(() => {
        this.signupLoading = false
      })
    },

    cancel() {
      this.open = false
      this.reset()
    },

    reset() {
      this.form = {
        activityId: null,
        title: null,
        content: null,
        category: "其他",
        activityTime: null,
        deadline: null,
        minCount: 0,
        limitCount: null,
        currentCount: 0,
        status: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        location: null,
        communityContact: null,
        communityContactPhone: null,
        providerName: null,
        providerPhone: null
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
      this.ids = selection.map(item => item.activityId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },

    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加社区活动"
    },

    handleUpdate(row) {
      this.reset()
      const activityId = row.activityId || this.ids
      getActivity(activityId).then(response => {
        this.form = response.data
        if (this.form.minCount === null || this.form.minCount === undefined) {
          this.form.minCount = 0
        }
        if (this.form.currentCount === null || this.form.currentCount === undefined) {
          this.form.currentCount = 0
        }
        this.open = true
        this.title = "修改社区活动"
      })
    },

    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          const minCount = Number(this.form.minCount || 0)
          const limitCount = Number(this.form.limitCount || 0)

          if (limitCount > 0 && minCount > limitCount) {
            this.$modal.msgError("最低报名人数不能大于人数上限")
            return
          }

          if (this.form.activityId != null) {
            updateActivity(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addActivity(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },

    handleDelete(row) {
      const activityIds = row.activityId || this.ids
      this.$modal.confirm('是否确认删除社区活动编号为"' + activityIds + '"的数据项？').then(function() {
        return delActivity(activityIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },

    handleExport() {
      this.download('system/activity/export', {
        ...this.queryParams
      }, `activity_${new Date().getTime()}.xlsx`)
    },

    /** 活动状态文字 */
    getActivityStatusText(row) {
      const isDeadline = this.isActivityDeadline(row)
      const isFull = this.isActivityFull(row)
      const isNotEnough = this.isActivityNotEnough(row)

      if (isDeadline && isNotEnough) {
        return "已截止但人数不足"
      }

      if (isDeadline) {
        return "已截止"
      }

      if (isFull) {
        return "人数已满"
      }

      return "报名中"
    },

    /** 活动状态颜色 */
    getActivityStatusType(row) {
      const isDeadline = this.isActivityDeadline(row)
      const isFull = this.isActivityFull(row)
      const isNotEnough = this.isActivityNotEnough(row)

      if (isDeadline && isNotEnough) {
        return "warning"
      }

      if (isDeadline) {
        return "info"
      }

      if (isFull) {
        return "danger"
      }

      return "success"
    },

    /** 判断活动报名是否已截止 */
    isActivityDeadline(row) {
      if (!row.deadline) {
        return false
      }

      const deadline = new Date(String(row.deadline).replace(/-/g, "/"))
      const now = new Date()

      return now > deadline
    },

    /** 判断活动人数是否已满 */
    isActivityFull(row) {
      const currentCount = Number(row.currentCount || 0)
      const limitCount = Number(row.limitCount || 0)

      return limitCount > 0 && currentCount >= limitCount
    },

    /** 判断已截止后人数是否不足 */
    isActivityNotEnough(row) {
      const currentCount = Number(row.currentCount || 0)
      const minCount = Number(row.minCount || 0)

      return minCount > 0 && currentCount < minCount
    }
  }
}
</script>

<style scoped>
</style>
