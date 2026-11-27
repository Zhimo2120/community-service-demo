<template>
  <view class="page">
    <image class="goods-img" :src="getImageUrl(currentImageUrl)" mode="aspectFill"></image>

    <view class="goods-card">
      <view class="goods-name">{{ goods.itemName }}</view>

      <view class="goods-row">
        <text class="points">{{ currentPrice }}积分</text>
        <text class="stock">分类：{{ goods.category }}</text>
      </view>

      <view class="info-box">
        <view class="info-row">
          <text class="label">品牌：</text>
          <text>{{ goods.brand || '暂无品牌' }}</text>
        </view>

        <view class="info-row">
          <text class="label">生产日期：</text>
          <text>{{ goods.productionDate || '暂无生产日期' }}</text>
        </view>

        <view class="info-row">
          <text class="label">保质期至：</text>
          <text>{{ goods.expirationDate || '暂无保质期信息' }}</text>
        </view>

        <view class="info-row">
          <text class="label">总库存：</text>
          <text>{{ goods.stock || 0 }}</text>
        </view>
      </view>

      <!-- SKU规格选择 -->
      <view class="sku-box" v-if="goods.skuList && goods.skuList.length > 0">
        <view class="sku-title">请选择规格</view>

        <view
          class="sku-item"
          v-for="sku in goods.skuList"
          :key="sku.skuId"
          :class="{
            active: selectedSkuId === sku.skuId,
            disabled: !sku.stock || sku.stock <= 0
          }"
          @click="selectSku(sku)"
        >
          <view class="sku-name">
            {{ sku.specOne || '默认' }} / {{ sku.specTwo || '默认' }}
          </view>

          <view class="sku-stock" v-if="sku.stock > 0">
            库存：{{ sku.stock }}　积分：{{ sku.price != null ? sku.price : goods.price }}
          </view>

          <view class="sku-stock disabled-text" v-else>
            暂无库存
          </view>
        </view>
      </view>

      <!-- 兑换数量 -->
      <view class="quantity-box">
        <text class="quantity-label">兑换数量</text>

        <view class="quantity-control">
          <button class="qty-btn" @click="decreaseQuantity">-</button>
          <text class="qty-num">{{ quantity }}</text>
          <button class="qty-btn" @click="increaseQuantity">+</button>
        </view>
      </view>

      <view class="total-points-box">
        <text>合计消耗：</text>
        <text class="total-points">{{ totalPoints }}积分</text>
      </view>

      <view class="desc-title">商品介绍</view>

      <view class="desc-text" v-if="goods.remark">
        <rich-text :nodes="goodsDesc"></rich-text>
      </view>

      <view class="desc-text" v-else>
        暂无商品介绍
      </view>
    </view>

    <view class="bottom-bar">
      <button class="exchange-btn" @click="confirmExchange">立即兑换</button>
    </view>
  </view>
</template>

<script>
import { getItem } from '@/api/item'
import { exchangeGoods as exchangeGoodsApi } from '@/api/points'
import request from '@/utils/request'

export default {
  data() {
    return {
      goodsId: null,
      goods: {},
      selectedSkuId: null,
      selectedSku: null,
      quantity: 1
    }
  },

  computed: {
    currentPrice() {
      if (this.selectedSku && this.selectedSku.price != null) {
        return Number(this.selectedSku.price)
      }
      return Number(this.goods.price || 0)
    },

    currentImageUrl() {
      if (this.selectedSku && this.selectedSku.imageUrl) {
        return this.selectedSku.imageUrl
      }
      return this.goods.imageUrl
    },

    currentStock() {
      if (this.selectedSku) {
        return Number(this.selectedSku.stock || 0)
      }
      return Number(this.goods.stock || 0)
    },

    totalPoints() {
      return this.currentPrice * this.quantity
    },

    goodsDesc() {
      return this.formatRichText(this.goods.remark || '')
    }
  },

  onLoad(options) {
    this.goodsId = Number(options.id)

    if (!this.goodsId) {
      uni.showToast({
        title: '商品ID不存在',
        icon: 'none'
      })
      return
    }

    this.getGoodsDetail()
  },

  methods: {
    getGoodsDetail() {
      getItem(this.goodsId).then(res => {
        console.log('商品详情返回结果：', res)

        this.goods = res.data || {}
        this.selectedSku = null
        this.selectedSkuId = null
        this.quantity = 1

        if (this.goods.skuList && this.goods.skuList.length > 0) {
          const firstSku = this.goods.skuList.find(sku => Number(sku.stock || 0) > 0)

          if (firstSku) {
            this.selectedSku = firstSku
            this.selectedSkuId = firstSku.skuId
          }
        }
      })
    },

    selectSku(sku) {
      if (!sku.stock || Number(sku.stock) <= 0) {
        uni.showToast({
          title: '该规格暂无库存',
          icon: 'none'
        })
        return
      }

      this.selectedSku = sku
      this.selectedSkuId = sku.skuId
      this.quantity = 1
    },

    decreaseQuantity() {
      if (this.quantity > 1) {
        this.quantity--
      }
    },

    increaseQuantity() {
      if (this.goods.skuList && this.goods.skuList.length > 0 && !this.selectedSku) {
        uni.showToast({
          title: '请先选择规格',
          icon: 'none'
        })
        return
      }

      if (this.quantity >= this.currentStock) {
        uni.showToast({
          title: '不能超过库存数量',
          icon: 'none'
        })
        return
      }

      this.quantity++
    },

    confirmExchange() {
      const user = this.getCurrentUser()

      if (!user.userId) {
        uni.showToast({
          title: '请先登录后再兑换',
          icon: 'none'
        })
        return
      }

      if (this.goods.skuList && this.goods.skuList.length > 0 && !this.selectedSkuId) {
        uni.showToast({
          title: '请选择规格',
          icon: 'none'
        })
        return
      }

      if (!this.quantity || this.quantity <= 0) {
        uni.showToast({
          title: '兑换数量不能小于1',
          icon: 'none'
        })
        return
      }

      if (this.quantity > this.currentStock) {
        uni.showToast({
          title: '库存不足',
          icon: 'none'
        })
        return
      }

      let specText = '默认规格'

      if (this.selectedSku) {
        specText =
          (this.selectedSku.specOne || '默认') +
          ' / ' +
          (this.selectedSku.specTwo || '默认')
      }

      uni.showModal({
        title: '确认兑换',
        content:
          '商品：' + (this.goods.itemName || '') +
          '\n规格：' + specText +
          '\n数量：' + this.quantity +
          '\n消耗积分：' + this.totalPoints + '积分',
        confirmText: '确认兑换',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            this.exchangeGoods()
          }
        }
      })
    },

    async exchangeGoods() {
      const user = this.getCurrentUser()

      if (!user.userId) {
        uni.showToast({
          title: '请先登录后再兑换',
          icon: 'none'
        })
        return
      }

      if (this.goods.skuList && this.goods.skuList.length > 0 && !this.selectedSkuId) {
        uni.showToast({
          title: '请选择规格',
          icon: 'none'
        })
        return
      }

      if (!this.quantity || this.quantity <= 0) {
        uni.showToast({
          title: '兑换数量不能小于1',
          icon: 'none'
        })
        return
      }

      if (this.quantity > this.currentStock) {
        uni.showToast({
          title: '库存不足',
          icon: 'none'
        })
        return
      }

      try {
        const res = await exchangeGoodsApi({
          userId: user.userId,
          userName: user.userName || '未填写姓名',
          itemId: this.goodsId,
          skuId: this.selectedSku ? this.selectedSku.skuId : null,
          quantity: this.quantity
        })

        uni.showToast({
          title: res.msg || '兑换成功',
          icon: 'success'
        })

        setTimeout(() => {
          this.goLatestOrderDetail(user.userId)
        }, 800)
      } catch (err) {
        uni.showToast({
          title: err.msg || err.message || '兑换失败',
          icon: 'none'
        })
      }
    },

    goLatestOrderDetail(userId) {
      request({
        url: '/system/points/exchange/list/' + userId,
        method: 'get'
      }).then(res => {
        const list = res.data || []

        if (list.length === 0) {
          uni.redirectTo({
            url: '/pages/mine/orderRecord/index'
          })
          return
        }

        const latestOrder = list[0]
        const data = encodeURIComponent(JSON.stringify(latestOrder))

        uni.navigateTo({
          url: '/pages/mine/orderRecord/detail?data=' + data
        })
      }).catch(() => {
        uni.redirectTo({
          url: '/pages/mine/orderRecord/index'
        })
      })
    },

    getImageUrl(imageUrl) {
      if (!imageUrl) {
        return '/static/logo.png'
      }

      // 处理数据库里已经保存成完整 localhost 地址的图片
      if (imageUrl.indexOf('http://localhost:8080') === 0) {
        return imageUrl.replace('http://localhost:8080', '/prod-api')
      }

      // 处理 127.0.0.1 地址
      if (imageUrl.indexOf('http://127.0.0.1:8080') === 0) {
        return imageUrl.replace('http://127.0.0.1:8080', '/prod-api')
      }

      // 处理后端返回的 /profile 开头图片
      if (imageUrl.indexOf('/profile') === 0) {
        return '/prod-api' + imageUrl
      }

      // 其他 http/https 图片，例如外部网络图片，保持原样
      if (imageUrl.indexOf('http') === 0) {
        return imageUrl
      }

      return imageUrl
    },

    getCurrentUser() {
      const storeUser = this.$store && this.$store.state && this.$store.state.user
        ? this.$store.state.user
        : {}

      const storageUserInfo = uni.getStorageSync('userInfo') || {}
      const storageUser = uni.getStorageSync('user') || {}

      return {
        userId:
          storeUser.id ||
          storeUser.userId ||
          storageUserInfo.id ||
          storageUserInfo.userId ||
          storageUser.id ||
          storageUser.userId,

        userName:
          storeUser.name ||
          storeUser.userName ||
          storeUser.nickName ||
          storageUserInfo.name ||
          storageUserInfo.userName ||
          storageUserInfo.nickName ||
          storageUser.name ||
          storageUser.userName ||
          storageUser.nickName,

        phone:
          storeUser.phonenumber ||
          storeUser.phone ||
          storageUserInfo.phonenumber ||
          storageUserInfo.phone ||
          storageUser.phonenumber ||
          storageUser.phone
      }
    },

    formatRichText(html) {
      if (!html) {
        return ''
      }

      let content = html

      // 处理富文本中写死的 localhost 图片
      content = content.replace(/src="http:\/\/localhost:8080\/profile/g, 'src="/prod-api/profile')
      content = content.replace(/src='http:\/\/localhost:8080\/profile/g, "src='/prod-api/profile")

      // 处理富文本中写死的 127.0.0.1 图片
      content = content.replace(/src="http:\/\/127\.0\.0\.1:8080\/profile/g, 'src="/prod-api/profile')
      content = content.replace(/src='http:\/\/127\.0\.0\.1:8080\/profile/g, "src='/prod-api/profile")

      // 处理富文本中 /profile 开头的图片
      content = content.replace(/src="\/profile/g, 'src="/prod-api/profile')
      content = content.replace(/src='\/profile/g, "src='/prod-api/profile")

      // 让富文本图片适配手机宽度
      content = content.replace(
        /<img/gi,
        '<img style="max-width:100%;height:auto;display:block;margin:10px 0;"'
      )

      return content
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  background-color: #fdf1e7;
  padding-bottom: 140rpx;
}

.goods-img {
  width: 100%;
  height: 500rpx;
  background-color: #eeeeee;
}

.goods-card {
  margin: 20rpx;
  padding: 24rpx;
  background-color: #ffffff;
  border-radius: 16rpx;
}

.goods-name {
  font-size: 34rpx;
  font-weight: bold;
  color: #333333;
  line-height: 48rpx;
}

.goods-row {
  margin-top: 20rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.points {
  font-size: 38rpx;
  color: #f26b1d;
  font-weight: bold;
}

.stock {
  font-size: 26rpx;
  color: #999999;
}

.info-box {
  margin-top: 24rpx;
  padding: 20rpx;
  background-color: #fff3e8;
  border-radius: 12rpx;
}

.info-row {
  font-size: 26rpx;
  color: #333333;
  margin-bottom: 14rpx;
}

.info-row:last-child {
  margin-bottom: 0;
}

.label {
  font-weight: bold;
  color: #333333;
}

.sku-box {
  margin-top: 28rpx;
}

.sku-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333333;
  margin-bottom: 18rpx;
}

.sku-item {
  padding: 20rpx;
  margin-bottom: 16rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 12rpx;
  background-color: #ffffff;
}

.sku-item.active {
  border-color: #f26b1d;
  background-color: #fff3e8;
}

.sku-item.disabled {
  background-color: #f5f5f5;
  color: #999999;
}

.sku-name {
  font-size: 28rpx;
  color: #333333;
}

.sku-stock {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #666666;
}

.disabled-text {
  color: #999999;
}

.quantity-box {
  margin-top: 28rpx;
  padding: 20rpx;
  background-color: #f8f9fb;
  border-radius: 12rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quantity-label {
  font-size: 28rpx;
  color: #333333;
  font-weight: bold;
}

.quantity-control {
  display: flex;
  align-items: center;
}

.qty-btn {
  width: 56rpx;
  height: 56rpx;
  line-height: 56rpx;
  padding: 0;
  font-size: 32rpx;
  color: #333333;
  background-color: #ffffff;
  border: 1rpx solid #dddddd;
  border-radius: 8rpx;
}

.qty-num {
  min-width: 70rpx;
  text-align: center;
  font-size: 30rpx;
  color: #333333;
}

.total-points-box {
  margin-top: 18rpx;
  font-size: 28rpx;
  color: #333333;
  text-align: right;
}

.total-points {
  color: #f26b1d;
  font-weight: bold;
}

.desc-title {
  margin-top: 36rpx;
  font-size: 30rpx;
  font-weight: bold;
  color: #333333;
}

.desc-text {
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #666666;
  line-height: 42rpx;
  word-break: break-all;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 120rpx;
  background-color: #ffffff;
  padding: 20rpx;
  box-sizing: border-box;
}

.exchange-btn {
  height: 80rpx;
  line-height: 80rpx;
  background: linear-gradient(135deg, #f6a04d 0%, #f26b1d 100%);
  border-radius: 40rpx;
  font-size: 30rpx;
}
</style>

