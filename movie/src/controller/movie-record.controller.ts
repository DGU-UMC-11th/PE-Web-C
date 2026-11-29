import {
  Body,
  Controller,
  HttpCode,
  HttpStatus,
  Post,
  Req,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiResponse, ApiTags } from '@nestjs/swagger';
import { CreateMovieRecordDto } from '../dto/create-movie-record.dto';
import { AuthGuard } from '../guard/auth.guard';
import type { AuthenticatedRequest } from '../guard/auth.guard';
import { MovieRecordService } from '../service/movie-record.service';

@ApiTags('영화 기록')
@ApiBearerAuth('bearerAuth')
@Controller('movie-records')
@UseGuards(AuthGuard)
export class MovieRecordController {
  constructor(private readonly movieRecordService: MovieRecordService) {}

  @ApiOperation({
    summary: '영화 기록 저장',
    description:
      '평점 등록과 즐겨찾기 추가를 한 번에 처리합니다(트랜잭션). 둘 중 하나라도 실패하면 모두 취소됩니다.',
  })
  @ApiResponse({
    status: 201,
    description: '저장 성공',
    schema: { example: {
      isSuccess: true,
      code: 'COMMON201',
      message: '영화 기록을 저장했습니다.',
      result: {
        rating: {
          ratingId: 1,
          movieId: 550,
          score: 5,
          comment: '정말 재밌어요',
          createdAt: '2026-09-13T21:00:00.000Z',
          updatedAt: '2026-09-13T21:00:00.000Z',
        },
        favorited: true,
      },
    } },
  })
  @ApiResponse({
    status: 401,
    description: '토큰이 없거나 유효하지 않음(AUTH401_2: 토큰 없음, AUTH401_3: 유효하지 않음, AUTH401_4: 만료)',
    schema: { example: {
      isSuccess: false,
      code: 'AUTH401_2',
      message: '로그인이 필요한 요청입니다.',
      result: null,
    } },
  })
  @ApiResponse({
    status: 404,
    description: '회원을 찾을 수 없음',
    schema: { example: {
      isSuccess: false,
      code: 'MEMBER404_1',
      message: '해당 회원을 찾을 수 없습니다.',
      result: null,
    } },
  })
  @ApiResponse({
    status: 409,
    description: '이미 평점 또는 즐겨찾기가 있음',
    schema: { example: {
      isSuccess: false,
      code: 'RATING409_1',
      message: '이미 이 영화에 평점을 남기셨습니다.',
      result: null,
    } },
  })
  @Post()
  @HttpCode(HttpStatus.CREATED)
  async create(
    @Req() request: AuthenticatedRequest,
    @Body() dto: CreateMovieRecordDto,
  ) {
    const memberId = request.memberId as number;
    const result = await this.movieRecordService.create(memberId, dto);

    return {
      isSuccess: true,
      code: 'COMMON201',
      message: '영화 기록을 저장했습니다.',
      result,
    };
  }
}
