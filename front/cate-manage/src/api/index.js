import {get, post} from './http'

//把参数拼成表单格式，POST 删除接口用
const form = (obj) => {
  const params = new URLSearchParams()
  Object.keys(obj).forEach(k => params.append(k, obj[k]))
  return params
}

export const getIdentity = () => get('auth/me')
export const logout = () => post('consumer/logout')

//============窗口相关================
//查询窗口
export const getAllFoodWindow = () => get(`foodWindow/allFoodWindow`)
//添加窗口
export const setFoodWindow = (params) => post(`foodWindow/add`, params)
//编辑窗口
export const updateFoodWindow = (params) => post(`foodWindow/update`, params)
//删除窗口
export const delFoodWindow = (id) => post(`foodWindow/delete`, form({id}))

//============美食相关================
//根据窗口id查询美食
export const foodOfFoodWindowId = (id) => get(`food/foodWindow/detail?foodWindowId=${id}`)
//添加用户
export const setFood = (params) => post(`food/add`, params)
//编辑美食
export const updateFood = (params) => post(`food/update`, params)
//删除美食
export const delFood = (id) => post(`food/delete`, form({id}))
//根据美食id查询美食对象
export const foodOfFoodId = (id) => get(`food/detail?foodId=${id}`)
//根据美食名获取美食对象
export const foodOfFoodName = (foodName) => get(`food/foodOfFoodName?foodName=${foodName}`)
//查询所有美食
export const allFood = () => get(`food/allFood`)
// //按照美食的id改变美食的vip状态
// export const changeVipStatus = ({
//   id,
//   isVip
// }) => post(`/listFood/change_vip_status/${id}/${isVip}`)

//============美食合集相关================
//查询美食合集
export const getAllFoodList = () => get(`foodList/allFoodList`)
//添加美食合集
export const setFoodList = (params) => post(`foodList/add`, params)
//编辑美食合集
export const updateFoodList = (params) => post(`foodList/update`, params)
//删除美食合集
export const delFoodList = (id) => post(`foodList/delete`, form({id}))

//============美食合集的美食相关============
//根据美食合集id查询美食列表
export const listFoodDetail = (foodListId) => get(`listFood/detail?foodListId=${foodListId}`)
//给美食合集增加美食
export const listFoodAdd = (params) => post(`listFood/add`, params)
//删除美食合集的美食
export const delListFood = (foodId, foodListId) => post(`listFood/delete`, form({foodId, foodListId}))

//============用户相关================
//查询用户
export const getAllConsumer = () => get(`consumer/allConsumer`)
//添加用户
export const setConsumer = (params) => post(`consumer/add`, params)
export const getRegistrationCaptcha = () => get('consumer/captcha')
//编辑用户
export const updateConsumer = (params) => post(`consumer/update`, params)
//删除用户
export const delConsumer = (id) => post(`consumer/delete`, form({id}))
//根据用户id查询该用户的详细信息
export const getUserOfId = (id) => get(`/consumer/publicInfo?id=${id}`)
// //修改会员状态
// export const updVipStatus = ({
//   id,
//   isVipUser
// }) => post(`/consumer/upd_vip_status/${id}/${isVipUser}`)

//===============收藏===================
//指定用户的收藏列表
export const getCollectOfUserId = (userId) => get(`/collect/collectOfUserId?userId=${userId}`)
//所有用户的收藏列表（管理端）
export const getAllCollect = () => get(`/collect/allCollect`)
//删除用户收藏的美食
export const deleteCollection = (userId, foodId) => post(`collect/delete`, form({userId, foodId}))

//===============评论===================
//指定美食合集的评论列表
export const getAllComment = (id, type) => {
  if (type == 0) {              //美食
    return get(`/comment/commentOfFoodId?foodId=${id}`)
  } else if (type == 1){                      //美食合集
    return get(`/comment/commentOfFoodListId?foodListId=${id}`)
  } else{
    return get(`/comment/commentOfFoodWindowId?foodWindowId=${id}`)//窗口
  }
}

//所有评论（管理端默认视图）
export const getAllComments = () => get(`/comment/allComment`)

//删除评论
export const deleteComment = (id) => post(`comment/delete`, form({id}))

//============菜单管理================
export const getAllMenu = () => get(`admin/menu/list`)
export const addMenu = (params) => post(`admin/menu/add`, params)
export const updateMenu = (params) => post(`admin/menu/update`, params)
export const deleteMenu = (id) => post(`admin/menu/delete`, form({id}))

//============角色管理================
export const getAllRole = () => get(`admin/role/list`)
export const getRoleMenuIds = (roleId) => get(`admin/role/menuIds?roleId=${roleId}`)
export const addRole = (params) => post(`admin/role/add`, params)
export const updateRole = (params) => post(`admin/role/update`, params)
export const deleteRole = (id) => post(`admin/role/delete`, form({id}))
export const assignRoleMenus = (roleId, menuIds) => post(`admin/role/menu`, form({roleId, menuIds: (menuIds || []).join(',')}))

// 统一用户授权
export const getUserRoleIds = userId => get(`admin/user/roleIds?userId=${userId}`)
export const assignUserRole = (userId, roleId) => post('admin/user/roles', form({userId, roleIds: roleId}))
export const setUserStatus = (userId, status) => post('admin/user/status', form({userId, status}))
