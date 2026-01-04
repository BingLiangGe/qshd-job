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
 * 2020-05-13 系统公告推送消息
 * </p>
 *
 * @author fuzball
 * @since 2020-05-13
 */
@TableName("sys_message_public")
public class SysMessagePublic extends Model<SysMessagePublic> {

    private static final long serialVersionUID = 1L;

    /**
     * 公共消息ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 定时开始推送时间，定时任务判断
     */
	@TableField("push_stattime")
	private Date pushStattime;
    /**
     * 推送过期时间，过期的消息定期标识删除
     */
	@TableField("push_endtime")
	private Date pushEndtime;
    /**
     * 标题
     */
	private String title;
    /**
     * 内容
     */
	private String content;
    /**
     * 是否发送：0，为发送，1，已发送
     */
	@TableField("is_send")
	private Integer isSend;
    /**
     * 是否删除：0未删除 1已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     * 推送状态   0 未推送   1 已推送
     */
	private Integer status;
    /**
     * 推送状态描述
     */
	@TableField("status_desc")
	private String statusDesc;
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
     * 推送范围
     */
	@TableField("push_range")
	private String pushRange;
    /**
     * 推送范围描述
     */
	@TableField("push_range_desc")
	private String pushRangeDesc;
    /**
     * 是否发送给全部用户：0不是全部用户 1全部系统用户
     */
	@TableField("is_send_all")
	private Integer isSendAll;
    /**
     * 推送总数
     */
	@TableField("push_total")
	private Integer pushTotal;
    /**
     * 已读总数
     */
	@TableField("read_total")
	private Integer readTotal;
    /**
     * 未读总数
     */
	@TableField("no_read_total")
	private Integer noReadTotal;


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

	public Date getPushStattime() {
		return pushStattime;
	}

	public void setPushStattime(Date pushStattime) {
		this.pushStattime = pushStattime;
	}

	public Date getPushEndtime() {
		return pushEndtime;
	}

	public void setPushEndtime(Date pushEndtime) {
		this.pushEndtime = pushEndtime;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Integer getIsSend() {
		return isSend;
	}

	public void setIsSend(Integer isSend) {
		this.isSend = isSend;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getStatusDesc() {
		return statusDesc;
	}

	public void setStatusDesc(String statusDesc) {
		this.statusDesc = statusDesc;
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

	public String getPushRange() {
		return pushRange;
	}

	public void setPushRange(String pushRange) {
		this.pushRange = pushRange;
	}

	public String getPushRangeDesc() {
		return pushRangeDesc;
	}

	public void setPushRangeDesc(String pushRangeDesc) {
		this.pushRangeDesc = pushRangeDesc;
	}

	public Integer getIsSendAll() {
		return isSendAll;
	}

	public void setIsSendAll(Integer isSendAll) {
		this.isSendAll = isSendAll;
	}

	public Integer getPushTotal() {
		return pushTotal;
	}

	public void setPushTotal(Integer pushTotal) {
		this.pushTotal = pushTotal;
	}

	public Integer getReadTotal() {
		return readTotal;
	}

	public void setReadTotal(Integer readTotal) {
		this.readTotal = readTotal;
	}

	public Integer getNoReadTotal() {
		return noReadTotal;
	}

	public void setNoReadTotal(Integer noReadTotal) {
		this.noReadTotal = noReadTotal;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
