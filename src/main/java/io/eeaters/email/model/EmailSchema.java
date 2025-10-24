package io.eeaters.email.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class EmailSchema {

	@Schema(description = "接收邮件请求")
	public record ReceiveEmailReq(
			@NotBlank(message = "163邮箱账号不能为空") @Email(message = "邮箱格式不正确") @Schema(description = "163邮箱账号",
					example = "your-email@163.com") String username,

			@NotBlank(message = "163邮箱授权码不能为空") @Schema(description = "163邮箱授权码",
					example = "your-auth-code") String password

	) {
	}

	@Schema(description = "邮箱中邮件的返回")
	public record EmailResp(@Schema(description = "邮件ID") String messageId,
			@Schema(description = "发件人") String fromUser, @Schema(description = "接收时间") LocalDateTime receivedDate,
			@Schema(description = "邮件主题") String subject, @Schema(description = "邮件内容") String content) {
	}

}