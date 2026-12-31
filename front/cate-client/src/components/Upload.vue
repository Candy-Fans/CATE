<template>
  <div class="avatar-upload" @dragover.prevent @drop.prevent="upload($event.dataTransfer.files[0])">
    <img :src="attachImageUrl(avatar)" alt="当前头像">
    <div>
      <input ref="file" type="file" hidden accept="image/jpeg,image/png" @change="selectFile">
      <el-button size="small" :loading="uploading" @click="$refs.file.click()">更换头像</el-button>
      <p>支持 JPG、PNG，最大 5 MB，上传后立即生效。</p>
    </div>
  </div>
</template>

<script>
import {mapGetters} from 'vuex'
import {mixin} from '../mixins'
import {updateAvatar} from '../api/index'

export default {
  name: 'avatar-upload',
  mixins: [mixin],
  data () {
    return {uploading: false}
  },
  computed: mapGetters(['avatar']),
  methods: {
    selectFile (event) {
      this.upload(event.target.files[0])
      event.target.value = ''
    },
    async upload (file) {
      if (!file || this.uploading) return
      if (!/^image\/(jpeg|png)$/.test(file.type) || !/\.(jpe?g|png)$/i.test(file.name)) {
        return this.notify('请选择 JPG 或 PNG 图片', 'error')
      }
      if (!file.size || file.size > 5 * 1024 * 1024) {
        return this.notify('图片不能为空或超过 5 MB', 'error')
      }
      this.uploading = true
      try {
        const res = await updateAvatar(this.userId, file)
        if (res.code !== 1 || !res.avatar) return this.notify(res.msg || '头像上传失败', 'error')
        this.$store.commit('setAvatar', res.avatar)
        this.notify('头像已更新', 'success')
      } catch (err) {
        this.notify((err.data && err.data.msg) || '头像上传失败，请重试', 'error')
      } finally {
        this.uploading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/var.scss';
.avatar-upload {
  display: flex;
  align-items: center;
  line-height: 20px;
  img {
    width: 72px;
    height: 72px;
    border-radius: 50%;
    object-fit: cover;
    margin-right: 20px;
  }
  p { margin-top: 6px; font-size: 12px; color: $color-grey; }
}
</style>
