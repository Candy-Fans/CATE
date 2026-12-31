<template>
    <div>
        <div class="comment">
            <h2>评论</h2>
            <div class="comment-msg">
                <div class="comment-img">
                    <img :src="attachImageUrl(avatar)" height="50px">
                    <!-- 评论区当前用户的头像 -->
                </div>
                <el-input class="comment-input" type="textarea" :rows="2" placeholder="请输入内容" v-model="textarea">
                </el-input>
            </div>
            <el-button type="primary" class="sub-btn" @click="postComment">评论</el-button>
        </div>
        <p>精彩评论：共{{commentList.length}}条评论</p>
        <ul class="popular" v-for="(item,index) in commentList" :key="item.id">
            <li>
                <div class="popular-img">
                    <img :src="attachImageUrl(item.avatar)">
                </div>
                <div class="popular-msg">
                    <ul>
                        <li class="name">{{item.nickname}}</li>
                        <li class="time">{{item.createTime}}</li>
                        <li class="content">{{item.content}}</li>
                    </ul>
                </div>
                <div class="up" ref="up" @click="postUp(item.id,item.up,index)">
                    <svg class="icon">
                        <use xlink:href="#icon-zan"></use>
                    </svg>
                    {{item.up}}
                </div>
            </li>
        </ul>
    </div>
</template>

<script>
import {mixin} from '../mixins';
import {mapGetters} from 'vuex';
import {setComment,setLike,getAllComment,getPublicUserInfo} from '../api/index';

export default {
    name: 'comment',
    mixins: [mixin],
    props: [
        'playId',       //美食或美食合集或窗口id
        'type'          //0美食、1美食合集2窗口
    ],
    computed:{
        ...mapGetters([
            'id',               //美食或美食合集id
            'loginIn',          //用户是否已登录
            'userId',           //当前登录用户id
            'avatar',           //当前登录用户头像
        ])
    },
    data(){
        return{
            textarea: '',        //存放输入的评论内容
            commentList: [],    //存放评论列表
            commentRequestId: 0 //仅应用最新一次评论加载结果
        }
    },
    watch: {
        playId () {
            this.commentList = [];
            this.getComment();
        },
        type () {
            this.commentList = [];
            this.getComment();
        }
    },
    mounted(){
        this.getComment();
    },
    beforeDestroy () {
        this.commentRequestId++;
    },
    methods: {
        //提交评论
        postComment(){
            if(this.loginIn){
                let params = new URLSearchParams();
                if(this.type == 0){
                    params.append('foodId',this.playId);
                }else if(this.type == 1){
                    params.append('foodListId',this.playId);
                }else{
                    params.append('foodWindowId',this.playId);
                }
                params.append('userId',this.userId);
                params.append('type',this.type);
                params.append('content',this.textarea);
                setComment(params)
                    .then(res => {
                        if(res.code == 1){
                            this.notify('评论成功','success');
                            this.textarea='';
                            this.getComment();
                        }else{
                            this.notify('评论失败','error');
                        }
                    })
                    .catch(err =>{
                        this.notify('评论失败','error');
                    })
            }else{
                this.rank = null;
                 this.notify('请先登录','warning');
            }
        },
        //评论列表
        async getComment(){
            const requestId = ++this.commentRequestId;
            try {
                const comments = await getAllComment(this.type,this.playId);
                const users = {};
                // 将作者绑定到评论对象，避免异步返回顺序改变昵称与正文的对应关系。
                const commentList = await Promise.all(comments.map(async item => {
                    if (!users[item.userId]) {
                        users[item.userId] = this.getUsers(item.userId);
                    }
                    const author = await users[item.userId];
                    return Object.assign({}, item, author);
                }));
                if (requestId === this.commentRequestId) {
                    this.commentList = commentList;
                }
            } catch (err) {
                if (requestId === this.commentRequestId) {
                    this.notify('评论加载失败','error');
                }
            }
        },
        //获取用户的头像和昵称
        getUsers(id){
            return getPublicUserInfo(id)
                .then(res => {
                        return {
                            nickname: res && res.nickname ? res.nickname : '已注销用户',
                            avatar: res && res.avatar ? res.avatar : ''
                        };
                    })
                    .catch(err =>{
                        return {nickname: '用户信息暂不可用', avatar: ''};
                    })
        },
        //给某一个评论点赞
        postUp(id,up,index){
            if(this.loginIn){
                let params = new URLSearchParams();
               
                params.append('id',id);
                params.append('up',up+1);
                setLike(params)
                    .then(res => {
                        if(res.code == 1){
                            this.$refs.up[index].children[0].style.color = '#2796cd';
                            this.getComment();
                        }else{
                            this.notify('点赞失败','error');
                        }
                    })
                    .catch(err =>{
                        this.notify('点赞失败','error');
                    })
            }else{
                this.rank = null;
                 this.notify('请先登录','warning');
            }
        }
    }
}
</script>
<style lang="scss" scoped>
@import '../assets/css/comment.scss';
</style>
