<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="物品名称" prop="itemName">
        <el-input
          v-model="queryParams.itemName"
          placeholder="请输入物品名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="分类" prop="category">
        <el-select
          v-model="queryParams.category"
          placeholder="请选择分类"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.supermarket_item_category"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="物资类别" prop="specialForCare">
        <el-select
          v-model="queryParams.specialForCare"
          placeholder="请选择物资类别"
          clearable
          style="width: 240px"
        >
          <el-option label="兑换物资" value="0" />
          <el-option label="慰问专用" value="1" />
        </el-select>
      </el-form-item>

      <el-form-item label="所属社区" prop="communityName">
        <el-select
          v-model="queryParams.communityName"
          placeholder="请选择所属社区"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.community_name"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="生产日期" prop="productionDate">
        <el-date-picker
          clearable
          v-model="queryParams.productionDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择生产日期"
        />
      </el-form-item>

      <el-form-item label="保质期至" prop="expirationDate">
        <el-date-picker
          clearable
          v-model="queryParams.expirationDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择保质期至"
        />
      </el-form-item>

      <el-form-item label="价格" prop="price">
        <el-input
          v-model="queryParams.price"
          placeholder="请输入价格"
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
          v-hasPermi="['system:item:add']"
        >新增</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:item:export']"
        >导出</el-button>
      </el-col>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="itemList">
      <el-table-column label="物品名称" align="center" prop="itemName" />

      <el-table-column label="图片" align="center" prop="imageUrl" width="100">
        <template slot-scope="scope">
          <image-preview
            v-if="scope.row.imageUrl"
            :src="scope.row.imageUrl"
            :width="50"
            :height="50"
          />
          <span v-else>无</span>
        </template>
      </el-table-column>

      <el-table-column label="分类" align="center" prop="category" />

      <el-table-column label="物资类别" align="center" prop="specialForCare">
        <template slot-scope="scope">
          <el-tag v-if="String(scope.row.specialForCare) === '1'" type="warning">慰问专用</el-tag>
          <el-tag v-else type="success">兑换物资</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="所属社区" align="center" prop="communityName">
        <template slot-scope="scope">
          <span>{{ scope.row.communityName || '全部社区' }}</span>
        </template>
      </el-table-column>

      <el-table-column label="生产日期" align="center" prop="productionDate" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.productionDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>

      <el-table-column label="保质期至" align="center" prop="expirationDate" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.expirationDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>

      <el-table-column label="价格" align="center" prop="price" />

      <el-table-column label="库存数量" align="center" prop="stock">
        <template slot-scope="scope">
          <span>{{ scope.row.stock || 0 }}</span>
        </template>
      </el-table-column>

      <el-table-column label="销量" align="center" prop="salesCount">
        <template slot-scope="scope">
          <span>{{ scope.row.salesCount || 0 }}</span>
        </template>
      </el-table-column>

      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <span v-if="scope.row.status === '1'">已上架</span>
          <span v-else>未上架</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row)"
          >查看</el-button>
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

    <!-- 添加或查看物品管理对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="1100px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" :disabled="viewMode">
        <el-row>
          <el-col :span="24">
            <el-form-item label="物品名称" prop="itemName">
              <el-input
                v-model="form.itemName"
                placeholder="请输入物品名称"
                clearable
                :disabled="viewMode"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="图片" prop="imageUrl">
              <image-preview
                v-if="viewMode && form.imageUrl"
                :src="form.imageUrl"
                :width="100"
                :height="100"
              />
              <span v-else-if="viewMode && !form.imageUrl">无</span>
              <image-upload v-else v-model="form.imageUrl" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="分类" prop="category">
              <el-select
                v-model="form.category"
                placeholder="请选择分类"
                clearable
                style="width: 100%"
                :disabled="viewMode"
              >
                <el-option
                  v-for="dict in dict.type.supermarket_item_category"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="物资类别" prop="specialForCare">
              <el-select
                v-model="form.specialForCare"
                placeholder="请选择物资类别"
                style="width: 100%"
                :disabled="viewMode"
              >
                <el-option label="兑换物资" value="0" />
                <el-option label="慰问专用" value="1" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="所属社区" prop="communityName">
              <el-select
                v-model="form.communityName"
                placeholder="请选择所属社区，不填则所有社区可见"
                clearable
                style="width: 100%"
                :disabled="viewMode"
              >
                <el-option
                  v-for="dict in dict.type.community_name"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
              <div class="form-tip">不选择社区时，表示所有社区用户都可以看到该物资</div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="生产日期" prop="productionDate">
              <el-date-picker
                clearable
                v-model="form.productionDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择生产日期"
                style="width: 100%"
                :disabled="viewMode"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="保质期至" prop="expirationDate">
              <el-date-picker
                clearable
                v-model="form.expirationDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择保质期至"
                style="width: 100%"
                :disabled="viewMode"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="价格" prop="price">
              <el-input v-model="form.price" placeholder="由SKU最低积分自动生成" disabled />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="库存数量" prop="stock">
              <el-input v-model="form.stock" disabled />
              <div class="form-tip">由下方 SKU 库存自动计算，无需手动填写</div>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="销量" prop="salesCount">
              <el-input v-model="form.salesCount" placeholder="销量自动统计" disabled />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="状态" prop="status">
              <el-select
                v-model="form.status"
                placeholder="请选择状态"
                clearable
                style="width: 100%"
                :disabled="viewMode"
              >
                <el-option label="未上架" value="0" />
                <el-option label="已上架" value="1" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="商品介绍" prop="remark">
              <div v-if="viewMode" class="rich-text-view" v-html="formatRichText(form.remark) || '暂无商品介绍'"></div>
              <editor v-else v-model="form.remark" :min-height="300" />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-divider content-position="left">SKU规格库存</el-divider>

            <el-table :data="form.skuList" border style="width: 100%; margin-bottom: 10px;">
              <el-table-column label="规格1" align="center" width="160">
                <template slot-scope="scope">
                  <el-input
                    v-model="scope.row.specOne"
                    placeholder="例如：蓝色"
                    :disabled="viewMode"
                  />
                </template>
              </el-table-column>

              <el-table-column label="规格2" align="center" width="160">
                <template slot-scope="scope">
                  <el-input
                    v-model="scope.row.specTwo"
                    placeholder="例如：M码 / 5kg"
                    :disabled="viewMode"
                  />
                </template>
              </el-table-column>

              <el-table-column label="所需积分" align="center" width="160">
                <template slot-scope="scope">
                  <el-input-number
                    v-model="scope.row.price"
                    :min="0"
                    :precision="2"
                    controls-position="right"
                    style="width: 130px;"
                    :disabled="viewMode"
                    @change="calcMinSkuPrice"
                  />
                </template>
              </el-table-column>

              <el-table-column label="规格图片" align="center" width="220">
                <template slot-scope="scope">
                  <image-preview
                    v-if="viewMode && scope.row.imageUrl"
                    :src="scope.row.imageUrl"
                    :width="100"
                    :height="100"
                  />
                  <span v-else-if="viewMode && !scope.row.imageUrl">无</span>
                  <image-upload
                    v-else
                    v-model="scope.row.imageUrl"
                    :limit="1"
                  />
                </template>
              </el-table-column>

              <el-table-column label="库存数量" align="center" width="160">
                <template slot-scope="scope">
                  <el-input-number
                    v-model="scope.row.stock"
                    :min="0"
                    :precision="0"
                    controls-position="right"
                    style="width: 130px;"
                    :disabled="viewMode"
                    @change="calcSkuTotalStock"
                  />
                </template>
              </el-table-column>

              <el-table-column label="销量" align="center" width="120">
                <template slot-scope="scope">
                  <el-input
                    v-model="scope.row.salesCount"
                    disabled
                    style="width: 100px;"
                  />
                </template>
              </el-table-column>

              <el-table-column v-if="!viewMode" label="操作" align="center" width="100">
                <template slot-scope="scope">
                  <el-button
                    size="mini"
                    type="text"
                    icon="el-icon-delete"
                    @click="removeSku(scope.$index)"
                  >删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-button
              v-if="!viewMode"
              type="primary"
              plain
              icon="el-icon-plus"
              size="mini"
              @click="addSku"
            >添加规格</el-button>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button v-if="!viewMode" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">{{ viewMode ? '关 闭' : '取 消' }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listItem, getItem, addItem, updateItem } from "@/api/system/item"

export default {
  name: "Item",
  dicts: ['supermarket_item_category', 'community_name'],
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      itemList: [],
      title: "",
      open: false,
      viewMode: false,

      queryParams: {
        pageNum: 1,
        pageSize: 10,
        itemName: null,
        imageUrl: null,
        category: null,
        communityName: null,
        productionDate: null,
        expirationDate: null,
        price: null,
        stock: null,
        salesCount: null,
        status: null,
        specialForCare: null
      },

      form: {},

      rules: {
        itemName: [
          { required: true, message: "物品名称不能为空", trigger: "blur" }
        ]
      }
    }
  },

  created() {
    this.getList()
  },

  methods: {
    /** 查询物品管理列表 */
    getList() {
      this.loading = true
      listItem(this.queryParams).then(response => {
        this.itemList = response.rows || []
        this.total = response.total || 0
        this.loading = false
      }).catch(() => {
        this.itemList = []
        this.total = 0
        this.loading = false
      })
    },

    cancel() {
      this.open = false
      this.viewMode = false
      this.reset()
    },

    reset() {
      this.form = {
        itemId: null,
        itemName: "",
        imageUrl: null,
        category: null,
        brand: null,
        specialForCare: "0",
        communityName: null,
        productionDate: null,
        expirationDate: null,
        price: null,
        stock: 0,
        salesCount: 0,
        status: "0",
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        skuList: []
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

    handleAdd() {
      this.viewMode = false
      this.reset()
      this.open = true
      this.title = "添加物品管理"

      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.clearValidate()
        }
      })
    },

    handleView(row) {
      this.viewMode = true
      this.reset()

      const itemId = row.itemId
      getItem(itemId).then(response => {
        this.form = response.data || {}

        if (this.form.itemName === undefined || this.form.itemName === null) {
          this.$set(this.form, "itemName", "")
        }

        if (!this.form.skuList) {
          this.$set(this.form, "skuList", [])
        }

        if (this.form.communityName === undefined) {
          this.$set(this.form, "communityName", null)
        }

        this.form.skuList.forEach(sku => {
          if (sku.price == null) {
            this.$set(sku, "price", this.form.price || 0)
          }

          if (sku.imageUrl == null) {
            this.$set(sku, "imageUrl", null)
          }

          if (sku.salesCount == null) {
            this.$set(sku, "salesCount", 0)
          }
        })

        if (this.form.stock == null) {
          this.form.stock = 0
        }

        if (this.form.salesCount == null) {
          this.$set(this.form, "salesCount", 0)
        }

        if (this.form.status == null) {
          this.form.status = "0"
        }

        if (this.form.specialForCare == null || this.form.specialForCare === '') {
          this.form.specialForCare = "0"
        } else {
          this.form.specialForCare = String(this.form.specialForCare)
        }

        this.calcSkuTotalStock()
        this.calcMinSkuPrice()

        this.open = true
        this.title = "查看物品详情"

        this.$nextTick(() => {
          if (this.$refs.form) {
            this.$refs.form.clearValidate()
          }
        })
      })
    },

    addSku() {
      if (this.viewMode) {
        return
      }

      if (!this.form.skuList) {
        this.$set(this.form, "skuList", [])
      }

      this.form.skuList.push({
        specOne: null,
        specTwo: null,
        price: this.form.price || 0,
        imageUrl: null,
        stock: 0,
        salesCount: 0,
        remark: null
      })

      this.calcSkuTotalStock()
      this.calcMinSkuPrice()
    },

    removeSku(index) {
      if (this.viewMode) {
        return
      }

      this.form.skuList.splice(index, 1)
      this.calcSkuTotalStock()
      this.calcMinSkuPrice()
    },

    calcSkuTotalStock() {
      if (!this.form.skuList || this.form.skuList.length === 0) {
        this.form.stock = 0
        return
      }

      let total = 0
      this.form.skuList.forEach(item => {
        const stock = Number(item.stock)
        if (!isNaN(stock)) {
          total += stock
        }
      })

      this.form.stock = total
    },

    /** 根据SKU价格自动计算商品最低价格 */
    calcMinSkuPrice() {
      if (!this.form.skuList || this.form.skuList.length === 0) {
        return
      }

      const priceList = this.form.skuList
        .map(item => item.price)
        .filter(price => price !== null && price !== undefined && price !== '')

      if (priceList.length === 0) {
        return
      }

      const minPrice = Math.min(...priceList.map(price => Number(price)))

      if (!isNaN(minPrice)) {
        this.form.price = minPrice
      }
    },

    cleanPath(value) {
      if (!value) {
        return value
      }

      if (typeof value !== "string") {
        return value
      }

      return value.replaceAll("/dev-api", "")
    },

    cleanRichText(value) {
      if (!value) {
        return value
      }

      if (typeof value !== "string") {
        return value
      }

      let content = value
      content = content.replaceAll("/dev-api", "")
      content = content.replaceAll('"', "'")

      return content
    },

    buildSubmitData() {
      const submitData = JSON.parse(JSON.stringify(this.form))

      if (submitData.specialForCare === null || submitData.specialForCare === undefined || submitData.specialForCare === '') {
        submitData.specialForCare = '0'
      } else {
        submitData.specialForCare = String(submitData.specialForCare)
      }

      submitData.imageUrl = this.cleanPath(submitData.imageUrl)
      submitData.remark = this.cleanRichText(submitData.remark)

      if (submitData.communityName === '') {
        submitData.communityName = null
      }

      if (submitData.salesCount == null || submitData.salesCount === '') {
        submitData.salesCount = 0
      }

      if (submitData.skuList && submitData.skuList.length > 0) {
        submitData.skuList = submitData.skuList.map(sku => {
          return {
            skuId: sku.skuId || null,
            itemId: sku.itemId || submitData.itemId || null,
            specOne: sku.specOne || null,
            specTwo: sku.specTwo || null,
            price: sku.price,
            imageUrl: this.cleanPath(sku.imageUrl),
            stock: sku.stock,
            remark: sku.remark || null
          }
        })
      } else {
        submitData.skuList = []
      }

      return submitData
    },

    submitForm() {
      if (this.viewMode) {
        return
      }

      this.$refs["form"].validate(valid => {
        if (valid) {
          this.calcMinSkuPrice()
          this.calcSkuTotalStock()

          const submitData = this.buildSubmitData()

          if (submitData.itemId != null) {
            updateItem(submitData).then(() => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addItem(submitData).then(() => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },

    handleExport() {
      this.download('system/item/export', {
        ...this.queryParams
      }, `item_${new Date().getTime()}.xlsx`)
    },

    formatRichText(html) {
      if (!html) {
        return ''
      }

      const baseUrl = process.env.VUE_APP_BASE_API

      return html.replace(/src="\/profile/g, 'src="' + baseUrl + '/profile')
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

.rich-text-view {
  min-height: 120px;
  padding: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: #f5f7fa;
  color: #606266;
  line-height: 1.8;
}

.rich-text-view img {
  max-width: 100%;
  height: auto;
}
</style>
