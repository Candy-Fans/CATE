package com.javaclimb.cate.controller;

import com.alibaba.fastjson.JSONObject;
import com.javaclimb.cate.domain.Collect;
import com.javaclimb.cate.domain.Recommend;
import com.javaclimb.cate.domain.Food;
import com.javaclimb.cate.service.CollectService;
import com.javaclimb.cate.service.FoodService;
import com.javaclimb.cate.utils.AuthUtil;
import com.javaclimb.cate.utils.Consts;
import org.apache.mahout.cf.taste.common.TasteException;
import org.apache.mahout.cf.taste.impl.common.FastByIDMap;
import org.apache.mahout.cf.taste.impl.model.GenericDataModel;//用了mahout包里的推荐过滤功能
import org.apache.mahout.cf.taste.impl.model.GenericPreference;
import org.apache.mahout.cf.taste.impl.model.GenericUserPreferenceArray;
import org.apache.mahout.cf.taste.impl.recommender.GenericItemBasedRecommender;
import org.apache.mahout.cf.taste.impl.similarity.UncenteredCosineSimilarity;
import org.apache.mahout.cf.taste.model.DataModel;
import org.apache.mahout.cf.taste.model.Preference;
import org.apache.mahout.cf.taste.model.PreferenceArray;
import org.apache.mahout.cf.taste.recommender.RecommendedItem;
import org.apache.mahout.cf.taste.recommender.Recommender;
import org.apache.mahout.cf.taste.similarity.ItemSimilarity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 收藏控制类
 */
@RestController
@RequestMapping("/collect")
public class CollectController {

    //推荐数量
    public static int cfCount = 5;
    @Autowired
    private CollectService collectService;
    @Autowired
    private FoodService foodService;

    /**
     * 添加收藏
     */
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addCollect(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        String userId = request.getParameter("userId");           //用户id
        String type = request.getParameter("type");               //收藏类型（0美食1美食合集）
        String foodId = request.getParameter("foodId");           //美食id
        String foodListId = request.getParameter("foodListId");           //美食id
        if (foodId == null || foodId.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "收藏美食为空");
            return jsonObject;
        }
        if (userId == null || userId.trim().isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户信息缺失");
            return jsonObject;
        }
        // 只能给自己收藏
        AuthUtil.requireSelf(Integer.valueOf(userId.trim()));
        if (collectService.existFoodId(Integer.parseInt(userId), Integer.parseInt(foodId))) {
            jsonObject.put(Consts.CODE, 2);
            jsonObject.put(Consts.MSG, "已收藏");
            return jsonObject;
        }

        //保存到收藏的对象中
        Collect Collect = new Collect();
        Collect.setUserId(Integer.parseInt(userId));
        Collect.setType(new Byte(type));
        Collect.setFoodId(Integer.parseInt(foodId));

        boolean flag = collectService.insert(Collect);
        if (flag) {   //保存成功
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "收藏成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "收藏失败");
        return jsonObject;
    }

    /**
     * 删除收藏（只能删自己的，管理员可代删）
     */
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public Object deleteCollect(HttpServletRequest request) {
        String userId = request.getParameter("userId");           //用户id
        String foodId = request.getParameter("foodId");           //美食id
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户信息缺失");
        }
        AuthUtil.requireSelfOrPerm(Integer.valueOf(userId.trim()), "collect:remove");
        boolean flag = collectService.deleteByUserIdFoodId(Integer.parseInt(userId), Integer.parseInt(foodId));
        return flag;
    }

    /**
     * 查询所有收藏（仅管理员）
     */
    @RequestMapping(value = "/allCollect", method = RequestMethod.GET)
    public Object allCollect(HttpServletRequest request) {
        AuthUtil.requirePerm("collect:list");
        return collectService.allCollect();
    }

    /**
     * 查询某个用户的收藏列表（本人或管理员）
     */
    @RequestMapping(value = "/collectOfUserId", method = RequestMethod.GET)
    public Object collectOfUserId(HttpServletRequest request) {
        String userId = request.getParameter("userId");          //用户id
        AuthUtil.requireSelfOrPerm(Integer.valueOf(userId), "collect:list");
        return collectService.collectOfUserId(Integer.parseInt(userId));
    }

    /**
     * 查询某个用户的推荐美食列表
     */
    @RequestMapping(value = "/topRecommendOfUserId", method = RequestMethod.GET)
    public Object topRecommendOfUserId(HttpServletRequest request) {
        Integer userId = AuthUtil.userId();
        AuthUtil.requireSelf(Integer.valueOf(request.getParameter("userId")));
        List<Recommend> allRecommend = new ArrayList<>();
        boolean hasFavorites = false;
        for (Collect item : collectService.allCollect()) {
            if (item.getFoodId() == null || item.getUserId() == null) continue;
            if (userId.equals(item.getUserId())) hasFavorites = true;
            Recommend r = new Recommend();
            r.setUserId(item.getUserId().longValue());
            r.setFoodId(item.getFoodId().longValue());
            r.setCommend(1);
            allRecommend.add(r);
        }
        if (!hasFavorites) return Collections.emptyList();
        List<Long> ids = baseItem(userId, getDadaModel(allRecommend));
        List<Food> foods = new ArrayList<>();
        if (ids != null) {
            for (Long id : ids) foods.add(foodService.selectByPrimaryKey(id.intValue()));
        }
        return foods;
    }

    /**
     * 根据数据库表数据，得到用户-美食收藏分数矩阵
     *
     * @param allRecommend
     * @return
     */
    public DataModel getDadaModel(List<Recommend> allRecommend) {
        System.out.println("数据库表的数据总数： " + allRecommend.size());
        if (allRecommend != null && allRecommend.size() > 0) {
            // 用户id当key，用户收藏的美食id列表当value，存到map里
            Map<Long, List<Preference>> map = new HashMap<Long, List<Preference>>();
            for (Recommend rItem : allRecommend) {
                List<Preference> preferenceList = new ArrayList<Preference>();
                Long userId = rItem.getUserId();
                Long foodId = rItem.getFoodId();
                Integer commend = rItem.getCommend();
                Integer preference = 0;
                if (commend != 0) {
                    preference = commend;
                    preferenceList.add(new GenericPreference(userId, foodId, preference));
                    if (map.containsKey(userId)) {
                        List<Preference> preferenceListTemp = map.get(userId);
                        preferenceListTemp.addAll(preferenceList);
                        map.put(userId, preferenceListTemp);
                    } else {
                        map.put(userId, preferenceList);
                    }
                }
            }

            FastByIDMap<PreferenceArray> preferences = new FastByIDMap<PreferenceArray>();
            Set<Long> set = map.keySet();
            for (Long i : set) {
                List<Preference> preList = map.get(i);
                preferences.put(i, new GenericUserPreferenceArray(preList));
            }
            DataModel model = new GenericDataModel(preferences);
            return model;

        } else {
            System.out.println("******数据库中没有任何美食收藏记录！******");
            return null;
        }
    }

    /**
     * 基于美食的协同过滤推荐
     *
     * @param userId
     * @param model
     * @return
     */
    public List<Long> baseItem(Integer userId, DataModel model) {
        if (model == null) {
            return null;
        }
        try {
            ItemSimilarity similarity = new UncenteredCosineSimilarity(model);
            Recommender recommender = new GenericItemBasedRecommender(model, similarity);
            List<RecommendedItem> items = recommender.recommend(userId.longValue(), cfCount);
            List<Long> cfItemIds = new ArrayList<Long>();
            System.out.println("推荐美食id集合：");
            for (RecommendedItem ri : items) {
                Long itemid = ri.getItemID();
                cfItemIds.add(itemid);
            }
            System.out.println(cfItemIds);
            return cfItemIds;
        } catch (TasteException e) {
            e.printStackTrace();
        }
        return null;
    }

}






















