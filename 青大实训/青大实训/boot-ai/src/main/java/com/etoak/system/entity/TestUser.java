

package com.etoak.system.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class TestUser {
      private Integer id;
      private String username;
      private String password;
      private Integer role;
      private String realname;

}
