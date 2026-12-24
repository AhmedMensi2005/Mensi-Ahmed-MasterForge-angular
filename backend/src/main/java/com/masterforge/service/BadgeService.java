package com.masterforge.service;

import com.masterforge.dto.response.EarnedBadgeResponse;
import java.util.List;

public interface BadgeService {
    List<EarnedBadgeResponse> listMyBadges(String authenticatedEmail);
}
