package caveira.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Arquivo acima do limite no envio de orçamento: volta para o formulário com o aviso, em vez da página de erro 413.
 * Em qualquer outro envio a exceção segue para o tratamento padrão (página error/413).
 */
@ControllerAdvice
public class ArquivoGrandeAdvice {

	static final String AVISO = "O arquivo passou de 10 MB. Compacte em ZIP ou mande pelo WhatsApp, e descreva a ideia aqui.";

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public String arquivoGrande(MaxUploadSizeExceededException e, HttpServletRequest request) throws MaxUploadSizeExceededException {
		if (!"/orcamento".equals(request.getRequestURI().substring(request.getContextPath().length()))) throw e;
		RequestContextUtils.getOutputFlashMap(request).put("erro", AVISO);
		return "redirect:/orcamento";
	}
}
