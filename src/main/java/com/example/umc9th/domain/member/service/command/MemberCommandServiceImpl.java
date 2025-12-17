package com.example.umc9th.domain.member.service.command;

import com.example.umc9th.domain.food.entity.Food;
import com.example.umc9th.domain.food.exception.FoodErrorCode;
import com.example.umc9th.domain.food.exception.FoodException;
import com.example.umc9th.domain.food.repository.FoodRepository;
import com.example.umc9th.domain.member.converter.MemberConverter;
import com.example.umc9th.domain.member.dto.request.MemberReqDTO;
import com.example.umc9th.domain.member.dto.response.MemberResDTO;
import com.example.umc9th.domain.member.entity.Member;
import com.example.umc9th.domain.member.entity.mapping.MemberFood;
import com.example.umc9th.domain.member.repository.MemberFoodRepository;
import com.example.umc9th.domain.member.repository.MemberRepository;
import com.example.umc9th.global.enums.Role; // [추가] Role import
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder; // [추가] PasswordEncoder import
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberCommandServiceImpl implements MemberCommandService {

    private final MemberRepository memberRepository;
    private final MemberFoodRepository memberFoodRepository;
    private final FoodRepository foodRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입
    @Override
    @Transactional
    public MemberResDTO.JoinDTO signup(MemberReqDTO.JoinDTO dto) {

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(dto.password());

        // 암호화된 비밀번호와 기본 Role 설정
        Member member = MemberConverter.toMember(dto, encodedPassword, Role.ROLE_USER);

        // DB 적용
        memberRepository.save(member);

        // 선호 음식 존재 여부 확인 및 저장 로직 (기존과 동일)
        if (dto.preferCategory() != null && !dto.preferCategory().isEmpty()) { // null 체크 추가 권장
            List<MemberFood> memberFoodList = new ArrayList<>();

            for (Long id : dto.preferCategory()) {
                Food food = foodRepository.findById(id)
                        .orElseThrow(() -> new FoodException(FoodErrorCode.NOT_FOUND));

                MemberFood memberFood = MemberFood.builder()
                        .member(member)
                        .food(food)
                        .build();

                memberFoodList.add(memberFood);
            }
            memberFoodRepository.saveAll(memberFoodList);
        }

        return MemberConverter.toJoinDTO(member);
    }
}