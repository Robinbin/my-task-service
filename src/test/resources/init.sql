CREATE TABLE person (
  id bigint NOT NULL AUTO_INCREMENT,
  person_name varchar(50) NOT NULL,
  email varchar(100) NOT NULL,
  status varchar(20) NOT NULL,
  created_at datetime NOT NULL,
  updated_at datetime NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE task (
  id bigint NOT NULL AUTO_INCREMENT,
  person_id bigint NOT NULL,
  description varchar(200) NOT NULL,
  priority bigint NOT NULL,
  status varchar(20) NOT NULL,
  due_date date NOT NULL,
  created_at datetime NOT NULL,
  updated_at datetime NOT NULL,
  PRIMARY KEY (id)
);
