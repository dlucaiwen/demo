package com.dlucaiwen.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 用户
 * </p>
 *
 * @author dlucaiwen
 * @since 2025-08-26
 */


@Data
@TableName("user")
public class UserEntity{

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账号
     */
    @TableField("userAccount")
    private String useraccount;

    /**
     * 密码
     */
    @TableField("userPassword")
    private String userpassword;

    /**
     * 用户昵称
     */
    @TableField("userName")
    private String username;

    /**
     * 用户头像
     */
    @TableField("userAvatar")
    private String useravatar;

    /**
     * 用户角色：user/admin/ban
     */
    @TableField("userRole")
    private String userrole;

    /**
     * 积分
     */
    @TableField("score")
    private Integer score;

    /**
     * 正在生成的图表数量
     */
    @TableField("generatingCount")
    private Integer generatingcount;

    /**
     * 创建时间
     */
    @TableField("createTime")
    private Date createtime;

    /**
     * 更新时间
     */
    @TableField("updateTime")
    private Date updatetime;

    /**
     * 是否删除
     */
    @TableField("isDelete")
    private Integer isdelete;

}
