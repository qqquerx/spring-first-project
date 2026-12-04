delete from notes;
alter table notes add column user_id bigint not null;
alter table notes add constraint notes_user_fk
    foreign key (user_id) references users (id)
    on delete cascade;
create index notes_user_id_idx on notes (user_id);
