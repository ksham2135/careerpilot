package com.careerpilot.service;

import com.careerpilot.exception.ResourceNotFoundException;
import com.careerpilot.model.dto.UserSkillRequest;
import com.careerpilot.model.entity.Skill;
import com.careerpilot.model.entity.User;
import com.careerpilot.model.entity.UserSkill;
import com.careerpilot.repository.SkillRepository;
import com.careerpilot.repository.UserRepository;
import com.careerpilot.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserSkillService {

    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public UserSkillService(UserSkillRepository userSkillRepository, UserRepository userRepository,
            SkillRepository skillRepository) {
        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public UserSkill addOrUpdateUserSkill(UserSkillRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        // Check if already exists
        UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(request.getUserId(), request.getSkillId())
                .orElse(new UserSkill());

        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setProficiencyLevel(request.getProficiencyLevel());

        return userSkillRepository.save(userSkill);
    }

    public List<UserSkill> getUserSkills(Long userId) {
        return userSkillRepository.findByUserId(userId);
    }

    @Transactional
    public void deleteUserSkill(Long userId, Long skillId) {
        UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(userId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("User skill not found"));
        userSkillRepository.delete(userSkill);
    }
}
