package com.example.pixel.mapper;

import com.example.pixel.entity.Account;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AccountMapper {

    @Insert("INSERT INTO account (email, username, password, permissions) " +
            "VALUES (#{email}, #{username}, #{password}, #{permissions})")
    @Options(useGeneratedKeys = true, keyProperty = "accountId")
    int insert(Account account);

    @Update("UPDATE account SET email = #{email}, username = #{username}, password = #{password}, permissions = #{permissions} " +
            "WHERE account_id = #{accountId}")
    int update(Account account);

    @Delete("DELETE FROM account WHERE account_id = #{accountId}")
    int deleteById(int accountId);

    @Select("SELECT * FROM account WHERE account_id = #{accountId}")
    Account selectById(int accountId);

    @Select("SELECT * FROM account WHERE email = #{email}")
    Account selectByEmail(String email);

    @Select("SELECT * FROM account")
    List<Account> selectAll();

    @Select("SELECT COUNT(*) FROM account WHERE email = #{email}")
    int countByEmail(String email);
}
