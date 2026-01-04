package com.gizwits.lease.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 2020-05-13 系统推送消息，用户消息信箱
 * </p>
 *
 * @author fuzball
 * @since 2020-05-13
 */
@TableName("sys_message_user_private")
public class SysMessageUserPrivate extends Model<SysMessageUserPrivate> {

    private static final long serialVersionUID = 1L;

    /**
     * 个人消息ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 内容
     */
	private String content;
    /**
     * 标题
     */
	private String title;
    /**
     * 是否已读：0 未读，1已读
     */
	@TableField("is_read")
	private Integer isRead;
    /**
     * 阅读时间
     */
	@TableField("read_time")
	private Date readTime;
    /**
     * 是否删除：0未删除 1已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     * 是否私人消息  默认为私有消息  0私有  1公共
     */
	@TableField("is_private")
	private Integer isPrivate;
    /**
     * 消息系统id
     */
	@TableField("sys_message_id")
	private Integer sysMessageId;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户昵称
     */
	private String username;
    /**
     * 联系方式
     */
	private String mobile;
    /**
     * 实名认证号码
     */
	@TableField("card_no")
	private String cardNo;
    /**
     * 实名认证姓名
     */
	@TableField("real_name")
	private String realName;
    /**
     * 用户标签
     */
	@TableField("user_label")
	private String userLabel;
    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;
    /**
     * 推送H5页面url地址
     */
	@TableField("push_h5_url")
	private String pushH5Url;
    /**
     * 推送APP内页地址
     */
	@TableField("push_app_url")
	private String pushAppUrl;
    /**
     * 推送类型
     */
	@TableField("push_type")
	private Integer pushType;
    /**
     * 推送类型描述
     */
	@TableField("push_type_desc")
	private String pushTypeDesc;
    /**
     * 发件人ID
     */
	@TableField("form_id")
	private Integer formId;
    /**
     * 发件人名称
     */
	@TableField("from_name")
	private String fromName;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Integer getIsRead() {
		return isRead;
	}

	public void setIsRead(Integer isRead) {
		this.isRead = isRead;
	}

	public Date getReadTime() {
		return readTime;
	}

	public void setReadTime(Date readTime) {
		this.readTime = readTime;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getIsPrivate() {
		return isPrivate;
	}

	public void setIsPrivate(Integer isPrivate) {
		this.isPrivate = isPrivate;
	}

	public Integer getSysMessageId() {
		return sysMessageId;
	}

	public void setSysMessageId(Integer sysMessageId) {
		this.sysMessageId = sysMessageId;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getRealName() {
		return realName;
	}

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public String getUserLabel() {
		return userLabel;
	}

	public void setUserLabel(String userLabel) {
		this.userLabel = userLabel;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getPushH5Url() {
		return pushH5Url;
	}

	public void setPushH5Url(String pushH5Url) {
		this.pushH5Url = pushH5Url;
	}

	public String getPushAppUrl() {
		return pushAppUrl;
	}

	public void setPushAppUrl(String pushAppUrl) {
		this.pushAppUrl = pushAppUrl;
	}

	public Integer getPushType() {
		return pushType;
	}

	public void setPushType(Integer pushType) {
		this.pushType = pushType;
	}

	public String getPushTypeDesc() {
		return pushTypeDesc;
	}

	public void setPushTypeDesc(String pushTypeDesc) {
		this.pushTypeDesc = pushTypeDesc;
	}

	public Integer getFormId() {
		return formId;
	}

	public void setFormId(Integer formId) {
		this.formId = formId;
	}

	public String getFromName() {
		return fromName;
	}

	public void setFromName(String fromName) {
		this.fromName = fromName;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
