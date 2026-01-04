package com.gizwits.boot.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * - 提供一个spring容器工具  可以让普通的java类调用spring的实例
 * 
 * @作者：胡剑波
 * @时间：2019年4月11日 上午11:28:46
 */
@Component
public class SpringUtils implements ApplicationContextAware{
	
	private static ApplicationContext applicationContext;
	
	/**
	 * 
	 * @作者：胡剑波
	 * @时间：2019年4月11日 上午11:30:19
	 */
	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		if(SpringUtils.applicationContext == null) {
            SpringUtils.applicationContext = applicationContext;
        }
        System.out.println("---------------------------------------------------------------------");
        System.out.println("======== SpringUtil 工具 已载入  by Bruce   ========");
        System.out.println("---------------------------------------------------------------------");
	}
	
	/**
	 * - 获取applicationContext
	 * 
	 * @作者：胡剑波
	 * @时间：2019年4月11日 上午11:31:23
	 * @return
	 * ApplicationContext
	 */
    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    /**
     * - 通过name获取 Bean.
     * 
     * @作者：胡剑波
     * @时间：2019年4月11日 上午11:31:31
     * @param name
     * @return
     * Object
     */
    public static Object getBean(String name){
        return getApplicationContext().getBean(name);
    }

    /**
     * - 通过class获取Bean.
     * 
     * @作者：胡剑波
     * @时间：2019年4月11日 上午11:31:40
     * @param <T>
     * @param clazz
     * @return
     * T
     */
    public static <T> T getBean(Class<T> clazz){
        return getApplicationContext().getBean(clazz);
    }

    /**
     * - 通过name,以及Clazz返回指定的Bean
     * 
     * @作者：胡剑波
     * @时间：2019年4月11日 上午11:31:51
     * @param <T>
     * @param name
     * @param clazz
     * @return
     * T
     */
    public static <T> T getBean(String name,Class<T> clazz){
        return getApplicationContext().getBean(name, clazz);
    }
	
}
