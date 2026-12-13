package ca.fxco.moreculling.api.config;

public interface ConfigSliderOption<T> {
   T getMin();

   T getMax();

   T getInterval();

   String getStringFormat();
}
