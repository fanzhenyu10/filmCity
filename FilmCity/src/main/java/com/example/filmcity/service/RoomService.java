package com.example.filmcity.service;

import com.example.filmcity.common.enums.RoleEnum;
import com.example.filmcity.entity.Account;
import com.example.filmcity.entity.Room;
import com.example.filmcity.mapper.RoomMapper;
import com.example.filmcity.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 影厅房间业务层方法
 */
@Service
public class RoomService {

    @Resource
    private RoomMapper roomMapper;

    public void add(Room room) {
        Account currentUser = TokenUtils.getCurrentUser();
        room.setCinemaId(currentUser.getId());
        roomMapper.insert(room);
    }

    public void updateById(Room room) {
        roomMapper.updateById(room);
    }

    public void deleteById(Integer id) {
        roomMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            roomMapper.deleteById(id);
        }
    }

    public Room selectById(Integer id) {
        return roomMapper.selectById(id);
    }

    public List<Room> selectAll(Room room) {
        return roomMapper.selectAll(room);
    }

    public PageInfo<Room> selectPage(Room room, Integer pageNum, Integer pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.CINEMA.name().equals(currentUser.getRole())) {
            room.setCinemaId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Room> list = roomMapper.selectAll(room);
        return PageInfo.of(list);
    }

}
