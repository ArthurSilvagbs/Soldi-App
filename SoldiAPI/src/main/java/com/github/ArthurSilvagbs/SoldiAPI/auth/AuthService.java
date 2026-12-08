package com.github.ArthurSilvagbs.SoldiAPI.auth;

import com.github.ArthurSilvagbs.SoldiAPI.auth.dto.LoginRequestDTO;
import com.github.ArthurSilvagbs.SoldiAPI.auth.dto.LoginResponseDTO;
import com.github.ArthurSilvagbs.SoldiAPI.auth.dto.RefreshTokenRequestDTO;
import com.github.ArthurSilvagbs.SoldiAPI.security.TokenService;
import com.github.ArthurSilvagbs.SoldiAPI.user.User;
import com.github.ArthurSilvagbs.SoldiAPI.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

   private final AuthenticationManager authManager;
   private final TokenService tokenService;
   private final RefreshTokenService refreshTokenService;
   private final UserService userService;

   @Transactional
   public LoginResponseDTO login(LoginRequestDTO dto) {

      UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(
         dto.email().trim().toLowerCase(),
         dto.senha()
      );

      Authentication authentication = authManager.authenticate(userAndPass);

      User user = (User) authentication.getPrincipal();

      String token = tokenService.generateToken(user);

      return new LoginResponseDTO(token, refreshTokenService.criar(user.getIdUser()));

   }

   // Sem @Transactional aqui: a transação do rotacionar precisa fazer commit mesmo ao recusar um reuso.
   public LoginResponseDTO refresh(RefreshTokenRequestDTO dto) {
      RefreshTokenService.Rotacao rotacao = refreshTokenService.rotacionar(dto.refreshToken());
      User user = userService.buscarPorId(rotacao.idUser());

      return new LoginResponseDTO(tokenService.generateToken(user), rotacao.novoToken());
   }

   public void logout(RefreshTokenRequestDTO dto) {
      refreshTokenService.revogar(dto.refreshToken());
   }

}
