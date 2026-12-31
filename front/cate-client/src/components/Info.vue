<template>
<div>
    <div class="info">
        <div class="title">
            <span>编辑个人资料</span>
        </div>
        <hr/>
        <div class="personal">
            <el-form :model="registerForm" ref="registerForm" label-width="90px" class="demo-ruleForm" :rules="rules">
                <el-form-item label="登录账号">
                    <el-input :value="username" readonly></el-input>
                </el-form-item>
                <el-form-item label="注册时间">
                    <el-input :value="createTime" readonly></el-input>
                </el-form-item>
                <el-form-item prop="nickname" label="用户昵称">
                    <el-input v-model="registerForm.nickname" placeholder="公开显示的昵称"></el-input>
                    <div class="nickname-hint">评论区将显示此昵称。可用 2–20 个汉字、字母、数字、_ 或 -。</div>
                </el-form-item>
                <el-form-item prop="password" label="新密码">
                    <el-input type="password" v-model="registerForm.password" placeholder="留空不修改"></el-input>
                </el-form-item>
            </el-form>
            <div class="btn">
                <div @click="saveMsg">保存</div>
                <div @click="goback(-1)">取消</div>
            </div>
        </div>
        
    </div>
</div>
</template>
<script>
import {mapGetters} from 'vuex'
import {rules} from '../assets/data/form'
import {mixin} from '../mixins'
import {updateUserMsg} from '../api/index'

export default {
    name: 'info',
    mixins: [mixin],
    data() {
        return {
            registerForm: { nickname: this.$store.getters.nickname, password: '' },
            rules: { nickname: rules.nickname }
        }
    },
    computed: mapGetters(['userId', 'username', 'createTime']),
    methods: {
        saveMsg() {
            this.$refs.registerForm.validate(async valid => {
                if (!valid) return;
                const {nickname, password} = this.registerForm;
                const params = new URLSearchParams();
                params.append('id', this.userId);
                params.append('nickname', nickname);
                if (password) params.append('password', password);
                try {
                    const res = await updateUserMsg(params);
                    if (res.code !== 1) return this.notify(res.msg || '修改失败', 'error');
                    this.$store.commit('setNickname', nickname);
                    this.notify('修改成功', 'success');
                    this.$router.push({path: '/'});
                } catch (err) {
                    this.notify((err.data && err.data.msg) || '修改失败', 'error');
                }
            });
        },
        goback(index){
            this.$router.go(index);
        }
    }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/info.scss';
.nickname-hint { font-size: 12px; line-height: 20px; color: #606266; }
</style>