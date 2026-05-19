package com.lottery.domain.lottery.model;

/**
 * 抽奖结果 — 值对象
 */
public class DrawResult {

    private String prizeId;
    private String prizeType;       // POINT_RETURN / THANKS / COUPON / PHYSICAL / GUARANTEE
    private String prizeName;
    private Long returnPoints;      // 返还积分（类型为 POINT_RETURN 时）
    private boolean guaranteeHit;   // 是否触保底
    private int guaranteeRemaining; // 距下次保底还需次数（如未触发）

    public DrawResult() {}

    public DrawResult(String prizeId, String prizeType, String prizeName,
                      Long returnPoints, boolean guaranteeHit, int guaranteeRemaining) {
        this.prizeId = prizeId;
        this.prizeType = prizeType;
        this.prizeName = prizeName;
        this.returnPoints = returnPoints;
        this.guaranteeHit = guaranteeHit;
        this.guaranteeRemaining = guaranteeRemaining;
    }

    /**
     * 快速构造"谢谢参与"
     */
    public static DrawResult thanks(int guaranteeRemaining) {
        return new DrawResult(null, "THANKS", "谢谢参与", 0L, false, guaranteeRemaining);
    }

    // ---- getters/setters ----
    public String getPrizeId() { return prizeId; }
    public void setPrizeId(String prizeId) { this.prizeId = prizeId; }
    public String getPrizeType() { return prizeType; }
    public void setPrizeType(String prizeType) { this.prizeType = prizeType; }
    public String getPrizeName() { return prizeName; }
    public void setPrizeName(String prizeName) { this.prizeName = prizeName; }
    public Long getReturnPoints() { return returnPoints; }
    public void setReturnPoints(Long returnPoints) { this.returnPoints = returnPoints; }
    public boolean isGuaranteeHit() { return guaranteeHit; }
    public void setGuaranteeHit(boolean guaranteeHit) { this.guaranteeHit = guaranteeHit; }
    public int getGuaranteeRemaining() { return guaranteeRemaining; }
    public void setGuaranteeRemaining(int guaranteeRemaining) { this.guaranteeRemaining = guaranteeRemaining; }
}