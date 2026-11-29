import { Test, TestingModule } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { ApiException } from '../exception/api.exception';
import { Member } from '../entity/member.entity';
import { Rating } from '../entity/rating.entity';
import { RatingService } from './rating.service';

describe('RatingService', () => {
  let ratingService: RatingService;

  // 진짜 DB 대신 들어갈 가짜 Repository입니다.
  const ratingRepository = {
    findOne: jest.fn(),
    save: jest.fn(),
    create: jest.fn(),
    remove: jest.fn(),
  };
  const memberRepository = {
    findOneBy: jest.fn(),
  };

  const member = { memberId: 1, nickname: '영화조아' } as Member;

  beforeEach(async () => {
    jest.clearAllMocks();

    const module: TestingModule = await Test.createTestingModule({
      providers: [
        RatingService,
        { provide: getRepositoryToken(Rating), useValue: ratingRepository },
        { provide: getRepositoryToken(Member), useValue: memberRepository },
      ],
    }).compile();

    ratingService = module.get<RatingService>(RatingService);
  });

  it('같은 영화에 평점을 중복 등록하면 409와 RATING409_1 예외를 던지고 저장하지 않는다', async () => {
    // given: 같은 회원이 같은 영화에 이미 평점을 남긴 상황
    memberRepository.findOneBy.mockResolvedValue(member);
    ratingRepository.findOne.mockResolvedValue({ ratingId: 1, movieId: 550 });

    // when & then: 409와 RATING409_1 예외가 나고, 저장은 시도조차 하지 않는다
    await expect(
      ratingService.create(1, { movieId: 550, score: 5 }),
    ).rejects.toMatchObject({ code: 'RATING409_1' });
    await expect(
      ratingService.create(1, { movieId: 550, score: 5 }),
    ).rejects.toBeInstanceOf(ApiException);
    expect(ratingRepository.save).not.toHaveBeenCalled();
  });

  it('남이 쓴 평점을 수정하려 하면 403과 RATING403_1 예외를 던지고 저장하지 않는다', async () => {
    // given: 평점의 주인은 2번 회원인데, 1번 회원이 수정하려는 상황
    ratingRepository.findOne.mockResolvedValue({
      ratingId: 10,
      movieId: 550,
      score: 3,
      member: { memberId: 2 },
    });

    // when & then: 403과 RATING403_1 예외가 나고, 저장은 시도조차 하지 않는다
    await expect(
      ratingService.update(1, 10, { score: 5 }),
    ).rejects.toMatchObject({ code: 'RATING403_1' });
    expect(ratingRepository.save).not.toHaveBeenCalled();
  });
});
