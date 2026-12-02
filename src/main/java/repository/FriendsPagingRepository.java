package repository;

import domain.Utilizator;
import util.paging.Page;
import util.paging.Pageable;

public interface FriendsPagingRepository {

    Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable);
}
