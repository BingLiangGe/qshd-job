package com.gizwits.lease.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.extension.injector.methods.additional.AlwaysUpdateSomeColumnById;
import com.baomidou.mybatisplus.extension.injector.methods.additional.InsertBatchSomeColumn;
import com.baomidou.mybatisplus.extension.injector.methods.additional.LogicDeleteByIdWithFill;
import com.gizwits.lease.base.methods.DeleteAll;
import com.gizwits.lease.base.methods.SelectOne;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义Sql注入
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/15 13:45
 **/
public class MySqlInjector extends DefaultSqlInjector {

    @Override
    public List<AbstractMethod> getMethodList(Class<?> mapperClass) {
        List<AbstractMethod> old_methodList = super.getMethodList(mapperClass);

        List<AbstractMethod> methodList = new ArrayList<>();
        old_methodList.forEach(method -> {
            if( method instanceof com.baomidou.mybatisplus.core.injector.methods.SelectOne){
                //覆盖原有SelectOne类、加入自定义方法
                methodList.add(new SelectOne());
            }else{
                methodList.add(method);
            }
        });

        //增加自定义方法
        methodList.add(new DeleteAll());
        /**
         * 以下 3 个为内置选装件
         * 头 2 个支持字段筛选函数
         */
        // 例: 不要指定了 update 填充的字段
        methodList.add(new InsertBatchSomeColumn(i -> i.getFieldFill() != FieldFill.UPDATE));
        methodList.add(new AlwaysUpdateSomeColumnById());
        methodList.add(new LogicDeleteByIdWithFill());
        return methodList;
    }
}
