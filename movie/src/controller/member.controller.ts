import {
  Body,
  Controller,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  Patch,
  Post,
  Req,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiResponse, ApiTags } from '@nestjs/swagger';
import { CreateMemberDto } from '../dto/create-member.dto';
import { MemberUpdateRequestDto } from '../dto/member-update-request.dto';
import { MemberService } from '../service/member.service';
import { AuthGuard } from '../guard/auth.guard';
import type { AuthenticatedRequest } from '../guard/auth.guard';

@ApiTags('회원')
@Controller('members')
export class MemberController {
  constructor(private readonly memberService: MemberService) {}

  @ApiOperation({
    summary: '내 정보 조회',
    description:
      '토큰의 주인인 회원의 이메일, 닉네임, 가입일을 조회합니다. 토큰이 필요합니다.',
  })
  @ApiBearerAuth('bearerAuth')
  @ApiResponse({
    status: 200,
    description: '조회 성공',
    schema: { example: {
      isSuccess: true,
      code: 'COMMON200',
      message: '회원 정보를 조회했습니다.',
      result: {
        email: 'challenger@umc.com',
        nickname: '영화조아',
        createdAt: '2026-09-13T21:00:00.000Z',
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
  @Get('me')
  @UseGuards(AuthGuard) // 이 줄이 없으면 토큰 없이도 호출됩니다
  async getMyInfo(@Req() request: AuthenticatedRequest) {
    // Guard가 request.memberId에 담아둔 값을 꺼냅니다
    const memberId = request.memberId as number;

    const result = await this.memberService.getMyInfo(memberId);
    return {
      isSuccess: true,
      code: 'COMMON200',
      message: '회원 정보를 조회했습니다.',
      result,
    };
  }

  @ApiOperation({
    summary: '내 정보 수정',
    description:
      '토큰의 주인인 회원의 닉네임을 수정합니다. 토큰이 필요합니다.',
  })
  @ApiBearerAuth('bearerAuth')
  @ApiResponse({
    status: 200,
    description: '수정 성공',
    schema: { example: {
      isSuccess: true,
      code: 'COMMON200',
      message: '회원 정보를 수정했습니다.',
      result: {
        email: 'challenger@umc.com',
        nickname: '영화덕후',
        createdAt: '2026-09-13T21:00:00.000Z',
      },
    } },
  })
  @ApiResponse({
    status: 400,
    description: '닉네임 형식이 올바르지 않음',
    schema: { example: {
      isSuccess: false,
      code: 'COMMON400',
      message: '닉네임은 2자 이상 12자 이하여야 합니다.',
      result: null,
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
    status: 409,
    description: '이미 사용 중인 닉네임',
    schema: { example: {
      isSuccess: false,
      code: 'MEMBER409_1',
      message: '이미 사용 중인 닉네임입니다.',
      result: null,
    } },
  })
  @Patch('me')
  @UseGuards(AuthGuard)
  async updateMyInfo(
    @Req() request: AuthenticatedRequest,
    @Body() dto: MemberUpdateRequestDto,
  ) {
    const memberId = request.memberId as number;

    const result = await this.memberService.updateMyInfo(memberId, dto);
    return {
      isSuccess: true,
      code: 'COMMON200',
      message: '회원 정보를 수정했습니다.',
      result,
    };
  }

  @ApiOperation({
    summary: '닉네임 중복 확인',
    description:
      '닉네임을 사용할 수 있는지 확인합니다. 토큰이 필요 없는 공개 API입니다. available이 true면 사용할 수 있습니다.',
  })
  @ApiResponse({
    status: 200,
    description: '확인 성공',
    schema: { example: { available: true } },
  })
  @Get('nickname/:nickname')
  checkNickname(@Param('nickname') nickname: string) {
    return this.memberService.checkNickname(nickname);
  }

  @ApiOperation({
    summary: '이메일 중복 확인',
    description:
      '이메일을 사용할 수 있는지 확인합니다. 토큰이 필요 없는 공개 API입니다. available이 true면 사용할 수 있습니다.',
  })
  @ApiResponse({
    status: 200,
    description: '확인 성공',
    schema: { example: { available: true } },
  })
  @Get('email/:email')
  checkEmail(@Param('email') email: string) {
    return this.memberService.checkEmail(email);
  }

  @ApiOperation({
    summary: '회원가입',
    description:
      '이메일, 비밀번호, 닉네임으로 회원을 등록합니다. 토큰이 필요 없는 공개 API입니다.',
  })
  @ApiResponse({
    status: 201,
    description: '회원가입 성공',
    schema: { example: {
      isSuccess: true,
      code: 'COMMON201',
      message: '회원가입에 성공했습니다.',
      result: {
        email: 'challenger@umc.com',
        nickname: '영화조아',
        createdAt: '2026-09-13T21:00:00.000Z',
      },
    } },
  })
  @ApiResponse({
    status: 400,
    description: '입력 형식이 올바르지 않음',
    schema: { example: {
      isSuccess: false,
      code: 'COMMON400',
      message: '올바른 이메일 형식이 아닙니다.',
      result: null,
    } },
  })
  @ApiResponse({
    status: 409,
    description: '이미 사용 중인 이메일 또는 닉네임',
    schema: { example: {
      isSuccess: false,
      code: 'COMMON409',
      message: '이미 사용 중인 이메일입니다.',
      result: null,
    } },
  })
  @Post()
  @HttpCode(HttpStatus.CREATED)
  async signUp(@Body() dto: CreateMemberDto) {
    const result = await this.memberService.signUp(dto);
    return {
      isSuccess: true,
      code: 'COMMON201',
      message: '회원가입에 성공했습니다.',
      result,
    };
  }
}
