<template>
	<view class="page">
		<view class="record-card" v-for="item in recordList" :key="item.signupId" @click="goDetail(item)">
			<view class="item-info">
				<view class="title-row">
					<view class="item-title">{{ formatTitle(item.activityTitle) }}</view>
					<view class="status-tag" :class="getStatusClass(item.status)">
						{{ getStatusText(item.status) }}
					</view>
				</view>

				<view class="item-row">
					活动时间：{{ formatTime(item.activityTime) }}
				</view>

				<view class="item-row">
					报名时间：{{ formatTime(item.signupTime || item.createTime) }}
				</view>

				<view class="item-row">
					活动地点：{{ formatText(item.activityLocation) }}
				</view>
			</view>

			<view class="right-arrow">›</view>
		</view>

		<view v-if="recordList.length === 0" class="empty">
			暂无报名记录
		</view>
	</view>
</template>

<script>
	import {
		listMySignup
	} from '@/api/activity'

	export default {
		data() {
			return {
				recordList: [],
				pageNum: 1,
				pageSize: 20
			}
		},

		onShow() {
			this.getRecordList()
		},

		methods: {
			getCurrentUserId() {
				const storeUser = this.$store.state.user || {}
				const storageUserInfo = uni.getStorageSync('userInfo') || {}
				const storageUser = uni.getStorageSync('user') || {}

				return storeUser.userId ||
					storeUser.id ||
					storageUserInfo.userId ||
					storageUserInfo.id ||
					storageUser.userId ||
					storageUser.id ||
					uni.getStorageSync('userId')
			},

			getRecordList() {
				const userId = this.getCurrentUserId()

				if (!userId) {
					this.$modal.showToast('没有获取到用户ID')
					return
				}

				listMySignup(userId, {
					pageNum: this.pageNum,
					pageSize: this.pageSize
				}).then(res => {
					this.recordList = res.rows || []
				}).catch(() => {
					this.recordList = []
				})
			},

			goDetail(item) {
				if (!item.activityId) {
					this.$modal.showToast('没有获取到活动ID')
					return
				}

				this.$tab.navigateTo('/pages/notice/detail?id=' + item.activityId)
			},

			formatTitle(title) {
				if (!title) {
					return '未命名活动'
				}
				return title
			},

			formatText(value) {
				if (value === null || value === undefined || value === '') {
					return '未设置'
				}
				return String(value)
			},

			formatTime(time) {
				if (!time) {
					return '未设置'
				}
				return String(time).substring(0, 19)
			},

			getStatusText(status) {
				if (String(status) === '0') {
					return '报名成功'
				}

				if (String(status) === '1') {
					return '已取消'
				}

				return '未知'
			},

			getStatusClass(status) {
				if (String(status) === '0') {
					return 'status-done'
				}

				if (String(status) === '1') {
					return 'status-cancel'
				}

				return 'status-unknown'
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background-color: #fff8f2;
		padding: 20rpx;
		box-sizing: border-box;
	}

	.record-card {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		display: flex;
		align-items: center;
	}

	.item-info {
		flex: 1;
		min-width: 0;
	}

	.title-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 18rpx;
	}

	.item-title {
		flex: 1;
		font-size: 32rpx;
		font-weight: bold;
		color: #333333;
		line-height: 44rpx;
		padding-right: 16rpx;
	}

	.status-tag {
		flex-shrink: 0;
		font-size: 22rpx;
		padding: 6rpx 14rpx;
		border-radius: 999rpx;
	}

	.status-done {
		color: #f26b1d;
		background-color: #fff0e6;
	}

	.status-cancel {
		color: #909399;
		background-color: #f0f0f0;
	}

	.status-unknown {
		color: #999999;
		background-color: #f5f5f5;
	}

	.item-row {
		font-size: 26rpx;
		color: #666666;
		line-height: 40rpx;
		margin-bottom: 6rpx;
	}

	.right-arrow {
		font-size: 46rpx;
		color: #cccccc;
		padding-left: 12rpx;
	}

	.empty {
		text-align: center;
		color: #999999;
		margin-top: 200rpx;
		font-size: 28rpx;
	}
</style>