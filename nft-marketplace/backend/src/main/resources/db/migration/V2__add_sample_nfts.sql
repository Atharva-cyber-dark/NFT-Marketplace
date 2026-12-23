-- "!" is not a valid password hash, so nobody can sign in as this account.
insert into app_user (username, password_hash, balance) values ('gallery', '!', 0);

insert into nft (name, description, price, listed, owner_id, creator_id, version)
select sample.name, sample.description, sample.price, true, u.id, u.id, 0
from app_user u
cross join (
    select 'First Light' as name, 'Morning shapes over a quiet city.' as description, 12.50 as price
    union all select 'Tide Table', 'Curves that follow the evening tide.', 24.00
    union all select 'Paper Garden', 'Cut-out leaves in a folded garden.', 8.75
    union all select 'Night Market', 'Lanterns and awnings after dark.', 40.00
    union all select 'Slow Signal', 'A radio message, drawn one beat at a time.', 18.20
    union all select 'Glass Orchard', 'Fruit trees seen through old windows.', 150.00
) sample
where u.username = 'gallery';
