<template>
  <view class="page">
    <!-- 顶部图片 -->
    <view class="banner-box">
      <image class="banner" src="/static/images/banner.png" mode="widthFix"></image>
    </view>

    <!-- 服务区域 -->
    <view class="service-card">
      <view class="service-title">微服务</view>

      <view class="service-row">
        <view class="service-item notice-service" @click="goNoticeList">
          <text class="service-name">公益服务</text>
        </view>

        <view class="service-item points-service" @click="goGoodsList">
          <text class="service-name">积分兑换</text>
        </view>
      </view>
    </view>

    <!-- 公益服务通知 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">公益服务通知</text>
        <text class="more" @click="goNoticeList">查看更多 ></text>
      </view>

      <view
        class="notice-item"
        v-for="item in noticeList"
        :key="item.activityId"
        @click="goNoticeDetail(item.activityId)"
      >
        <view class="notice-top">
          <view class="notice-title">
            {{ item.title || '未命名活动' }}
          </view>

          <view class="status-tag" :class="getActivityStatusClass(item)">
            {{ getActivityStatusText(item) }}
          </view>
        </view>

        <view class="notice-row">
          <text class="notice-label">活动分类：</text>
          <text class="notice-value">{{ formatText(item.category) }}</text>
        </view>

        <view class="notice-row">
          <text class="notice-label">活动时间：</text>
          <text class="notice-value">{{ formatDateTime(item.activityTime) }}</text>
        </view>

        <view class="notice-row">
          <text class="notice-label">报名人数：</text>
          <text class="notice-value">
            {{ formatCount(item.currentCount) }} / {{ formatLimit(item.limitCount) }}
          </text>
        </view>
      </view>

      <view class="empty-text" v-if="noticeList.length === 0">
        暂无活动通知
      </view>
    </view>

    <!-- 推荐商品 -->
    <view class="section">
      <view class="recommend-title">推荐商品</view>

      <view class="goods-grid">
        <view
          class="goods-card"
          v-for="item in goodsList"
          :key="item.itemId"
          @click="goGoodsDetail(item.itemId)"
        >
          <image class="goods-img" :src="getImageUrl(item.imageUrl)" mode="aspectFill"></image>

          <view class="goods-name">{{ item.itemName }}</view>

          <view class="goods-info">
            <text class="points">{{ item.price }}积分</text>
            <text class="stock">{{ item.category }}</text>
          </view>
        </view>
      </view>

      <view class="empty-text" v-if="goodsList.length === 0">
        暂无推荐商品
      </view>
    </view>
  </view>
</template>

<script>
import { listItem } from '@/api/item'
import { listActivity } from '@/api/activity'
import config from '@/config'

export default {
  data() {
    return {
      noticeList: [],
      goodsList: []
    }
  },

  onLoad() {
    this.getActivityList()
    this.getGoodsList()
  },

  onShow() {
    this.getActivityList()
    this.getGoodsList()
  },

  methods: {
    /** 获取首页最新2条活动 */
    getActivityList() {
      listActivity({
        pageNum: 1,
        pageSize: 2,
        status: '0'
      }).then(res => {
        console.log('首页活动列表返回结果：', res)
        this.noticeList = res.rows || []
      }).catch(() => {
        this.noticeList = []
      })
    },

    /** 获取推荐商品 */
    getGoodsList() {
      listItem({
        pageNum: 1,
        pageSize: 6,
        status: '1'
      }).then(res => {
        console.log('物品列表返回结果：', res)
        this.goodsList = res.rows || []
      }).catch(() => {
        this.goodsList = []
      })
    },

    getImageUrl(imageUrl) {
      if (!imageUrl) {
        return '/static/logo.png'
      }

      if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
        return imageUrl
      }

      return config.baseUrl + imageUrl
    },

    formatText(value) {
      if (value === null || value === undefined || value === '') {
        return '未设置'
      }

      return String(value)
    },

    formatDate(value) {
      if (!value) {
        return ''
      }

      return value.toString().substring(0, 10)
    },

    formatDateTime(value) {
      if (!value) {
        return '未设置'
      }

      return value.toString().substring(0, 16)
    },

    formatCount(value) {
      if (value === null || value === undefined || value === '') {
        return 0
      }

      return value
    },

    formatLimit(value) {
      if (value === null || value === undefined || value === '') {
        return '不限'
      }

      return value
    },

    getActivityStatusText(item) {
      const now = new Date().getTime()

      if (item.deadline) {
        const deadlineTime = new Date(item.deadline).getTime()
        if (!isNaN(deadlineTime) && now > deadlineTime) {
          return '已截止'
        }
      }

      const limitCount = Number(item.limitCount)
      const currentCount = Number(item.currentCount)

      if (!isNaN(limitCount) && limitCount > 0 && !isNaN(currentCount) && currentCount >= limitCount) {
        return '人数已满'
      }

      return '报名中'
    },

    getActivityStatusClass(item) {
      const statusText = this.getActivityStatusText(item)

      if (statusText === '报名中') {
        return 'status-open'
      }

      if (statusText === '人数已满') {
        return 'status-full'
      }

      if (statusText === '已截止') {
        return 'status-end'
      }

      return 'status-end'
    },

    goNoticeList() {
      uni.navigateTo({
        url: '/pages/notice/index'
      })
    },

    goNoticeDetail(id) {
      if (!id) {
        return
      }

      uni.navigateTo({
        url: '/pages/notice/detail?id=' + id
      })
    },

    goGoodsList() {
      uni.navigateTo({
        url: '/pages/goods/index'
      })
    },

    goGoodsDetail(id) {
      uni.navigateTo({
        url: '/pages/goods/detail?id=' + id
      })
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  background-color: #fdf1e7;
  padding-bottom: 30rpx;
}

.banner-box {
  width: 100%;
  background-color: #fff7ef;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 30rpx 0 20rpx;
  box-sizing: border-box;
}

.banner {
  width: 70%;
  display: block;
}

.service-card {
  margin: 20rpx;
  padding: 20rpx;
  background-color: #ffffff;
  border-radius: 16rpx;
}

.service-title {
  font-size: 28rpx;
  color: #8a6a55;
  margin-bottom: 16rpx;
}

.service-row {
  display: flex;
  gap: 20rpx;
}

.service-item {
  flex: 1;
  height: 90rpx;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notice-service {
  background-color: #ffd9c2;
}

.points-service {
  background-color: #ffd9c2;
}

.service-name {
  font-size: 30rpx;
  color: #f26b1d;
  font-weight: bold;
}

.section {
  margin: 20rpx;
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 20rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333333;
}

.more {
  font-size: 24rpx;
  color: #a86a3d;
}

.notice-item {
  padding: 18rpx 0;
  border-bottom: 1px solid #f3e4d8;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.notice-title {
  flex: 1;
  font-size: 30rpx;
  font-weight: bold;
  color: #333333;
  line-height: 40rpx;
  padding-right: 16rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-tag {
  flex-shrink: 0;
  font-size: 22rpx;
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
}

.status-open {
  color: #f26b1d;
  background-color: #fff0e6;
}

.status-full {
  color: #fa541c;
  background-color: #fff2e8;
}

.status-end {
  color: #909399;
  background-color: #f0f0f0;
}

.notice-row {
  display: flex;
  align-items: center;
  font-size: 24rpx;
  color: #666666;
  line-height: 38rpx;
  margin-top: 4rpx;
}

.notice-label {
  color: #8a6a55;
  flex-shrink: 0;
}

.notice-value {
  color: #666666;
}

.empty-text {
  padding: 30rpx 0;
  text-align: center;
  font-size: 26rpx;
  color: #b8a08f;
}

.recommend-title {
  width: 200rpx;
  height: 52rpx;
  line-height: 52rpx;
  text-align: center;
  margin: 0 auto 20rpx;
  background-color: #f26b1d;
  color: #ffffff;
  font-size: 28rpx;
  border-radius: 30rpx;
}

.goods-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.goods-card {
  background-color: #fff9f4;
  border-radius: 14rpx;
  overflow: hidden;
  padding-bottom: 16rpx;
}

.goods-img {
  width: 100%;
  height: 280rpx;
  background-color: #f7eee8;
}

.goods-name {
  font-size: 26rpx;
  color: #333333;
  line-height: 36rpx;
  height: 72rpx;
  margin: 14rpx 14rpx 0;
  overflow: hidden;
}

.goods-info {
  margin: 12rpx 14rpx 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.points {
  font-size: 30rpx;
  color: #f26b1d;
  font-weight: bold;
}

.stock {
  font-size: 22rpx;
  color: #9c8a7a;
}
</style>