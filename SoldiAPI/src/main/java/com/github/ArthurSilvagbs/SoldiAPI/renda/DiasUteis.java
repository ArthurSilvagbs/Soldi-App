package com.github.ArthurSilvagbs.SoldiAPI.renda;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.time.YearMonth;
import java.util.Set;

public final class DiasUteis {

   private static final Set<MonthDay> FERIADOS_FIXOS = Set.of(
         MonthDay.of(Month.JANUARY, 1),
         MonthDay.of(Month.APRIL, 21),
         MonthDay.of(Month.MAY, 1),
         MonthDay.of(Month.SEPTEMBER, 7),
         MonthDay.of(Month.OCTOBER, 12),
         MonthDay.of(Month.NOVEMBER, 2),
         MonthDay.of(Month.NOVEMBER, 15),
         MonthDay.of(Month.DECEMBER, 25));

   private static final MonthDay CONSCIENCIA_NEGRA = MonthDay.of(Month.NOVEMBER, 20);
   private static final int PRIMEIRO_ANO_DA_CONSCIENCIA_NEGRA = 2024;

   private DiasUteis() {
   }

   public static int contar(YearMonth mes) {
      int total = 0;
      for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
         if (ehDiaUtil(mes.atDay(dia))) {
            total++;
         }
      }
      return total;
   }

   private static boolean ehDiaUtil(LocalDate data) {
      if (data.getDayOfWeek() == DayOfWeek.SATURDAY || data.getDayOfWeek() == DayOfWeek.SUNDAY) {
         return false;
      }
      return !ehFeriado(data);
   }

   private static boolean ehFeriado(LocalDate data) {
      MonthDay dia = MonthDay.from(data);
      if (FERIADOS_FIXOS.contains(dia)) {
         return true;
      }
      if (dia.equals(CONSCIENCIA_NEGRA) && data.getYear() >= PRIMEIRO_ANO_DA_CONSCIENCIA_NEGRA) {
         return true;
      }
      return data.equals(pascoa(data.getYear()).minusDays(2));
   }

   private static LocalDate pascoa(int ano) {
      int a = ano % 19;
      int b = ano / 100;
      int c = ano % 100;
      int h = (19 * a + b - b / 4 - (8 * b + 13) / 25 + 15) % 30;
      int l = (32 + 2 * (b % 4) + 2 * (c / 4) - h - c % 4) % 7;
      int m = (a + 11 * h + 22 * l) / 451;
      int posicao = h + l - 7 * m + 114;
      return LocalDate.of(ano, posicao / 31, posicao % 31 + 1);
   }
}
