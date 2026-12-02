package br.com.edge.UniNotas.service;

import br.com.edge.UniNotas.config.TokenProvider;
import br.com.edge.UniNotas.database.model.RefreshTokenEntity;
import br.com.edge.UniNotas.database.model.UserEntity;
import br.com.edge.UniNotas.database.repository.UserRepository;
import br.com.edge.UniNotas.dto.LoginDto;
import br.com.edge.UniNotas.dto.RefreshTokenRequestDto;
import br.com.edge.UniNotas.dto.TokenDto;
import br.com.edge.UniNotas.exception.BadRequestException;
import br.com.edge.UniNotas.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    public TokenDto login(LoginDto loginDto) throws NotFoundException, BadRequestException {
        UserEntity user = userRepository.findByEmail(loginDto.getEmail());

        if (user == null) {
            throw new NotFoundException("Usuário não encontrado com o e-mail informado");
        }

        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new BadRequestException("Senha incorreta");
        }

        String accessToken = tokenProvider.gerarToken(user.getEmail());
        RefreshTokenEntity refreshToken = refreshTokenService.createRefreshToken(user);

        return TokenDto.builder()
                .token(accessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    public TokenDto refreshToken(RefreshTokenRequestDto requestDto) throws NotFoundException, BadRequestException {
        RefreshTokenEntity refreshToken = refreshTokenService.findByToken(requestDto.getRefreshToken())
                .orElseThrow(() -> new NotFoundException("Refresh token não encontrado no sistema"));

        refreshToken = refreshTokenService.verifyExpiration(refreshToken);

        UserEntity user = refreshToken.getUser();
        String newAccessToken = tokenProvider.gerarToken(user.getEmail());

        return TokenDto.builder()
                .token(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }
}
