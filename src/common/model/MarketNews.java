package common.model;

import java.time.LocalDateTime;

public class MarketNews {
    private String title;
    private String content;
    private String effectIndustry;
    private double effectRate;
    private LocalDateTime newsTime;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getEffectIndustry() { return effectIndustry; }
    public void setEffectIndustry(String effectIndustry) { this.effectIndustry = effectIndustry; }
    public double getEffectRate() { return effectRate; }
    public void setEffectRate(double effectRate) { this.effectRate = effectRate; }
    public LocalDateTime getNewsTime() { return newsTime; }
    public void setNewsTime(LocalDateTime newsTime) { this.newsTime = newsTime; }
}
