package com.staymanager.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.staymanager.backend.entity.Role;
import com.staymanager.backend.entity.User;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

  @Mock private JwtEncoder jwtEncoder;

  @Mock private Jwt jwt;

  @InjectMocks private JwtService jwtService;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(jwtService, "expirationMinutes", 60L);
  }

  @ParameterizedTest
  @EnumSource(Role.class)
  void generateTokenContainsExpectedHeaderAndClaims(Role role) {
    final User user = new User();
    user.setId(1L);
    user.setRole(role);

    when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);
    when(jwt.getTokenValue()).thenReturn("test-token");

    final String result = jwtService.generateToken(user);

    ArgumentCaptor<JwtEncoderParameters> captor =
        ArgumentCaptor.forClass(JwtEncoderParameters.class);

    verify(jwtEncoder).encode(captor.capture());

    final JwtEncoderParameters parameters = captor.getValue();
    final JwtClaimsSet claims = parameters.getClaims();

    assertEquals("test-token", result);
    assertEquals(MacAlgorithm.HS256, parameters.getJwsHeader().getAlgorithm());

    assertEquals("staymanager", claims.getClaimAsString("iss"));
    assertEquals("1", claims.getSubject());
    assertEquals(role.name(), claims.getClaimAsString("role"));

    assertNotNull(claims.getIssuedAt());
    assertEquals(claims.getIssuedAt().plus(60, ChronoUnit.MINUTES), claims.getExpiresAt());
  }
}
