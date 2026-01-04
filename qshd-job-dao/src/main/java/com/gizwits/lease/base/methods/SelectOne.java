package com.gizwits.lease.base.methods;

import com.baomidou.mybatisplus.core.enums.SqlMethod;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * * 查询一条记录
 *  * 重写父类selectOne方法、解决父类查出多条记录是抛出异常
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/15 13:47
 **/
public class SelectOne extends AbstractMethod {

    protected static Logger log = LoggerFactory.getLogger(SelectOne.class);

   /**
    * 注入自定义 MappedStatement
    *
    * @Author 胡剑波（Bruce）
    * @Date  2020/06/15 16:09
    * @param mapperClass mapper 接口
    * @param modelClass  mapper 泛型
    * @param tableInfo   数据库表反射信息
    * @return org.apache.ibatis.mapping.MappedStatement
    **/
    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {

        //查询语句
        String whereSql = this.sqlWhereEntityWrapper(true, tableInfo);
        //增加分页语句（3.x 默认如果有多条数据会抛出异常、所以重写改方法）
        whereSql += " limit 1";

        /* mapper 接口方法名一致 */
        SqlMethod sqlMethod = SqlMethod.SELECT_ONE;

        SqlSource sqlSource = languageDriver.createSqlSource(
                configuration,
                String.format(sqlMethod.getSql(),
                    this.sqlSelectColumns(tableInfo, true), tableInfo.getTableName(),
                    whereSql,
                    sqlComment()
                ),
                modelClass);

        return this.addSelectMappedStatementForTable(mapperClass, sqlMethod.getMethod(), sqlSource, tableInfo);
    }
}
