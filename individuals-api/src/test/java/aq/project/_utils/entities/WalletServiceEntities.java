package aq.project._utils.entities;

import aq.project.dto.CreateWalletRequestDto;
import aq.project.dto.WalletInfoResponseDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletServiceEntities {

    public static CreateWalletRequestDto getCreateWalletRequestDto() {
        CreateWalletRequestDto createWalletRequestDto = new CreateWalletRequestDto();

        createWalletRequestDto.setUserId(UUID.randomUUID());
        createWalletRequestDto.setName("My Personal Wallet");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(85.58));
        createWalletRequestDto.setCurrencyCode("USD");
        createWalletRequestDto.setUserType(CreateWalletRequestDto.UserTypeEnum.PERSONAL);
        createWalletRequestDto.setCreator("Creator");
        createWalletRequestDto.setModifier("Modifier");
        createWalletRequestDto.setWalletStatus(CreateWalletRequestDto.WalletStatusEnum.ACTIVE);

        return createWalletRequestDto;
    }

    public static WalletInfoResponseDto getWalletInfoResponseDto() {
        WalletInfoResponseDto walletInfoResponseDto = new WalletInfoResponseDto();

        walletInfoResponseDto.setWalletId(UUID.randomUUID());
        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setName("My Personal Wallet");
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(100.00));
        walletInfoResponseDto.setCurrencyCode("USD");
        walletInfoResponseDto.setUserType(WalletInfoResponseDto.UserTypeEnum.PERSONAL);
        walletInfoResponseDto.setCreator("Creator");
        walletInfoResponseDto.setModifier("Modifier");
        walletInfoResponseDto.setWalletStatus(WalletInfoResponseDto.WalletStatusEnum.ACTIVE);
        walletInfoResponseDto.setCreatedAt(OffsetDateTime.now());
        walletInfoResponseDto.setModifiedAt(OffsetDateTime.now());

        return walletInfoResponseDto;
    }
}