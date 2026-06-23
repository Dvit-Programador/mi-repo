create database if not exists crud;
use crud;

create table if not exists tipo_usuario(
    id_tipoUsuario char(5) primary key,
    descripcion varchar(50)
);

create table if not exists USUARIOS(
    id int auto_increment primary key,
    nombre varchar(50),
    correo varchar(100),
    usuario varchar(50),
    contraseña varchar(255),
    id_tipoUsuarios char(5),
    foreign key (id_tipoUsuarios) references tipo_usuario(id_tipoUsuario)
);