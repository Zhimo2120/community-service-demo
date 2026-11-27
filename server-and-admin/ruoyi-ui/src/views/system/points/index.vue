<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="用户ID" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入用户ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="用户姓名" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="请输入用户姓名"
          clearable
          @keyup.enter.native="handleQuery"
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
          v-hasPermi="['system:points:add']"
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
          v-hasPermi="['system:points:edit']"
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
          v-hasPermi="['system:points:remove']"
        >删除</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-upload2"
          size="mini"
          @click="handleImportOnce"
          v-hasPermi="['system:points:add']"
        >一次性导入发放</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:points:export']"
        >导出</el-button>
      </el-col>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="pointsList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="用户ID" align="center" prop="userId" />
      <el-table-column label="用户姓名" align="center" prop="userName" />
      <el-table-column label="当前积分" align="center" prop="points" />
      <el-table-column label="备注" align="center" prop="remark" />

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:points:edit']"
          >修改</el-button>

          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:points:remove']"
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

    <!-- 添加或修改用户积分对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="用户姓名" prop="userId">
              <el-select
                v-model="form.userId"
                placeholder="请选择用户"
                filterable
                clearable
                style="width: 100%"
                @change="handleUserChange"
              >
                <el-option
                  v-for="user in userOptions"
                  :key="user.userId"
                  :label="(user.nickName || user.userName) + '（ID：' + user.userId + '）'"
                  :value="user.userId"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="当前积分" prop="points">
              <el-input v-model="form.points" placeholder="请输入当前积分" />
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

    <!-- 一次性导入发放积分对话框 -->
    <el-dialog :title="upload.title" :visible.sync="upload.open" width="420px" append-to-body>
      <el-upload
        ref="upload"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <div class="el-upload__tip text-center" slot="tip">
          <div>仅允许导入 xls、xlsx 格式文件。</div>
          <div style="margin-top: 8px; color: #E6A23C;">
            表头请使用：用户ID、用户姓名、发放积分、备注
          </div>
          <div style="margin-top: 6px; color: #909399;">
            导入后会立即发放积分，只发放一次，不会生成每月规则。
          </div>
        </div>
      </el-upload>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitImportOnce">确 定</el-button>
        <el-button @click="upload.open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getToken } from "@/utils/auth"
import { listPoints, getPoints, delPoints, addPoints, updatePoints } from "@/api/system/points"
import { listUser } from "@/api/system/user"

export default {
  name: "Points",

  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      pointsList: [],
      title: "",
      open: false,
      userOptions: [],

      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        userName: null
      },

      form: {},

      upload: {
        open: false,
        title: "一次性导入发放积分",
        isUploading: false,
        headers: {
          Authorization: "Bearer " + getToken()
        },
        url: process.env.VUE_APP_BASE_API + "/system/points/importOnce"
      },

      rules: {
        userId: [
          { required: true, message: "请选择用户", trigger: "change" }
        ]
      }
    }
  },

  created() {
    this.getList()
    this.getUserOptions()
  },

  methods: {
    /** 查询用户积分列表 */
    getList() {
      this.loading = true
      listPoints(this.queryParams).then(response => {
        this.pointsList = response.rows
        this.total = response.total
        this.loading = false
      })
    },

    cancel() {
      this.open = false
      this.reset()
    },

    reset() {
      this.form = {
        pointsId: null,
        userId: null,
        userName: null,
        points: null,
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
      this.ids = selection.map(item => item.pointsId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },

    handleAdd() {
      this.reset()
      this.open = true
      this.title = "添加用户积分"
    },

    handleUpdate(row) {
      this.reset()
      const pointsId = row.pointsId || this.ids
      getPoints(pointsId).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改用户积分"
      })
    },

    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.pointsId != null) {
            updatePoints(this.form).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addPoints(this.form).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },

    handleDelete(row) {
      const pointsIds = row.pointsId || this.ids
      this.$modal.confirm('是否确认删除用户积分编号为"' + pointsIds + '"的数据项？').then(function() {
        return delPoints(pointsIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },

    handleExport() {
      this.download('system/points/export', {
        ...this.queryParams
      }, `points_${new Date().getTime()}.xlsx`)
    },

    getUserOptions() {
      listUser({
        pageNum: 1,
        pageSize: 1000
      }).then(response => {
        this.userOptions = response.rows || []
      })
    },

    handleUserChange(userId) {
      const user = this.userOptions.find(item => item.userId === userId)

      if (user) {
        this.form.userId = user.userId
        this.form.userName = user.nickName || user.userName
      }
    },

    /** 打开一次性导入发放积分弹窗 */
    handleImportOnce() {
      this.upload.open = true
      this.upload.isUploading = false
      this.$nextTick(() => {
        if (this.$refs.upload) {
          this.$refs.upload.clearFiles()
        }
      })
    },

    /** 文件上传中 */
    handleFileUploadProgress() {
      this.upload.isUploading = true
    },

    /** 文件上传成功 */
    handleFileSuccess(response) {
      this.upload.isUploading = false

      if (response.code === 200) {
        this.upload.open = false
        this.$refs.upload.clearFiles()
        this.$modal.msgSuccess(response.msg || "导入成功")
        this.getList()
      } else {
        this.$modal.msgError(response.msg || "导入失败")
      }
    },

    /** 提交一次性导入 */
    submitImportOnce() {
      this.$refs.upload.submit()
    }
  }
}
</script>
