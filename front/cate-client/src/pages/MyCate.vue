<template>
    <div class="my-cate">
        <div class="album-slide">
            <div class="album-img">
                <img :src="attachImageUrl(avatar)">
            </div>
            <ul class="album-info">
                <li>{{ nickname }}</li>
            </ul>
        </div>
        <div class="album-content">
            <div class="album-title">
                我的收藏
            </div>
            <div class="foods-body">
                <album-content :foodList="collectList">
                    <template slot="title">共收藏 {{ collection.length }} 道美食</template>
                </album-content>
            </div>
        </div>
    </div>
</template>

<script>
import {mixin} from '../mixins';
import {mapGetters} from 'vuex';
import {getCollectOfUserId,foodOfFoodId} from '../api/index';
import AlbumContent from "../components/AlbumContent";

export default {
    name: 'my-cate',
    mixins: [mixin],
    components:{
        AlbumContent
    },
    data(){
        return {
            collection: [],     //收藏的美食列表
            collectList: [],    //收藏的美食列表（带美食详情）
        }
    },
    computed:{
        ...mapGetters([
            'nickname', 'avatar',
            'userId',           //当前登录用户id
        ])
    },
    mounted(){
        this.getCollection(this.userId);
    },
    methods:{
        //获取我的收藏列表
        getCollection(userId){
            getCollectOfUserId(userId)
                .then(res =>{
                        this.collection = res;
                        //通过美食id获取美食信息   
                        for(let item of this.collection){
                            this.getFoodsOfIds(item.foodId);
                        }             
                    })
                .catch(err => {
                    console.log(err);
                })
        },
        //通过美食id获取美食信息   
        getFoodsOfIds(id){
            foodOfFoodId(id)
                .then(res =>{
                        this.collectList.push(res);
                    })
                .catch(err => {
                    console.log(err);
                })
        }
    }
}
</script>

<style lang="scss" scoped>
@import '../assets/css/my-cate.scss';
</style>