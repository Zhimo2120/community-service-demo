<template>
  <view class="page">
    <view class="page-title">兑换物资</view>

    <!-- 分类筛选 -->
    <scroll-view class="category-scroll" scroll-x="true" show-scrollbar="false">
      <view class="category-tabs">
        <view
          class="category-tab"
          :class="{ active: currentCategory === item.value }"
          v-for="item in categoryList"
          :key="item.value"
          @click="changeCategory(item.value)"
        >
          {{ item.label }}
        </view>
      </view>
    </scroll-view>

    <view class="goods-grid" v-if="goodsList.length > 0">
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
          <text class="stock">库存 {{ item.stock || 0 }}</text>
        </view>

        <view class="category">
          {{ item.category || '未分类' }}
        </view>
      </view>
    </view>

    <view class="empty-text" v-if="!loading && goodsList.length === 0">
      暂无可兑换物资
    </view>

    <view class="load-more" v-if="goodsList.length > 0">
      <text v-if="loading">加载中...</text>
      <text v-else-if="noMore">没有更多物资了</text>
      <text v-else>上拉加载更多</text>
    </view>
  </view>
</template>

<script>
import { listItem } from '@/api/item'

export default {
  data() {
    return {
      goodsList: [],
      pageNum: 1,
      pageSize: 20,
      total: 0,
      loading: false,
      noMore: false,

      // 当前选中的分类，空字符串表示全部
      currentCategory: '',

      // 分类列表
      categoryList: [
        { label: '全部', value: '' },
        { label: '食品', value: '食品' },
        { label: '饮料', value: '饮料' },
        { label: '衣物', value: '衣物' },
        { label: '其他', value: '其他' }
      ]
    }
  },

  onLoad() {
    this.refreshGoodsList()
  },

  onShow() {
    this.refreshGoodsList()
  },

  // 页面下拉刷新
  onPullDownRefresh() {
    this.refreshGoodsList()
  },

  // 页面滑到底部
  onReachBottom() {
    this.loadMoreGoods()
  },

  methods: {
    // 切换分类
    changeCategory(category) {
      if (this.currentCategory === category) {
        return
      }

      this.currentCategory = category
      this.refreshGoodsList()
    },

    refreshGoodsList() {
      this.pageNum = 1
      this.goodsList = []
      this.total = 0
      this.noMore = false
      this.getGoodsList()
    },

    loadMoreGoods() {
      if (this.loading || this.noMore) {
        return
      }

      this.pageNum++
      this.getGoodsList()
    },

    getGoodsList() {
      this.loading = true

      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        status: '1'
      }

      // 选择“全部”时不传 category
      if (this.currentCategory) {
        params.category = this.currentCategory
      }

      listItem(params).then(res => {
        console.log('兑换物资列表返回结果：', res)

        const rows = res.rows || []
        this.total = res.total || 0

        if (this.pageNum === 1) {
          this.goodsList = rows
        } else {
          this.goodsList = this.goodsList.concat(rows)
        }

        if (this.goodsList.length >= this.total || rows.length === 0) {
          this.noMore = true
        }

        this.loading = false
        uni.stopPullDownRefresh()
      }).catch(() => {
        this.loading = false
        uni.stopPullDownRefresh()
      })
    },

    getImageUrl(imageUrl) {
      if (!imageUrl) {
        return '/static/logo.png'
      }

      if (imageUrl.startsWith('http')) {
        return imageUrl
      }

      return 'http://localhost:8080' + imageUrl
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
  padding: 20rpx;
  box-sizing: border-box;
}

.page-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333333;
  margin-bottom: 20rpx;
}

/* 分类横向滚动 */
.category-scroll {
  width: 100%;
  white-space: nowrap;
  margin-bottom: 24rpx;
}

.category-tabs {
  display: flex;
  flex-direction: row;
  align-items: center;
}

.category-tab {
  flex-shrink: 0;
  padding: 12rpx 28rpx;
  margin-right: 16rpx;
  border-radius: 999rpx;
  background-color: #fff9f4;
  color: #8a6a55;
  font-size: 26rpx;
  border: 2rpx solid #f3dfcf;
}

.category-tab.active {
  background-color: #f26b1d;
  color: #ffffff;
  border-color: #f26b1d;
  font-weight: bold;
}

.goods-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.goods-card {
  background-color: #fff9f4;
  border-radius: 16rpx;
  overflow: hidden;
  padding-bottom: 16rpx;
}

.goods-img {
  width: 100%;
  height: 220rpx;
  background-color: #f7eee8;
}

.goods-name {
  font-size: 28rpx;
  color: #333333;
  font-weight: bold;
  line-height: 38rpx;
  height: 76rpx;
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

.category {
  margin: 12rpx 14rpx 0;
  font-size: 22rpx;
  color: #8a6a55;
}

.empty-text {
  padding: 80rpx 0;
  text-align: center;
  font-size: 28rpx;
  color: #b8a08f;
}

.load-more {
  padding: 30rpx 0;
  text-align: center;
  font-size: 24rpx;
  color: #b8a08f;
}
</style>